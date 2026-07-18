package com.example.repository

import com.example.database.VerificationTokensTable
import com.example.model.VerificationTokenType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Instant

class VerificationTokenRepoImpl: VerificationTokenRepo {
    override suspend fun create(
        userId: UUID,
        tokenHash: String,
        tokenType: VerificationTokenType,
        expiresAt: Instant
    ) = withContext(Dispatchers.IO) {
        transaction {
            val insertedRow = VerificationTokensTable.insert {
                it[VerificationTokensTable.userId] = userId
                it[VerificationTokensTable.tokenHash] = tokenHash
                it[VerificationTokensTable.type] = tokenType.name
                it[VerificationTokensTable.expiresAt] = expiresAt
                it[VerificationTokensTable.isUsed] = false
                it[VerificationTokensTable.createdAt] = Clock.System.now()
                it[VerificationTokensTable.updatedAt] = Clock.System.now()
            }
            Unit
        }
    }

    override suspend fun findByValidHashAndType(
        tokenType: VerificationTokenType,
        tokenHash: String
    ): VerificationTokenRecord? = withContext(Dispatchers.IO) {
        transaction {
            VerificationTokensTable
                .selectAll()
                .where { VerificationTokensTable.type eq tokenType.name }
                .andWhere { VerificationTokensTable.tokenHash eq tokenHash }
                .andWhere { VerificationTokensTable.isUsed eq false }
                .map {
                    VerificationTokenRecord(
                        id = it[VerificationTokensTable.id].value,
                        userId = it[VerificationTokensTable.userId].value,
                        tokenType = VerificationTokenType.valueOf(it[VerificationTokensTable.type])
                    )
                }
                .singleOrNull()
        }
    }

    override suspend fun markTokenUsed(id: UUID): Boolean = withContext(Dispatchers.IO) {
        transaction {
            val updatedRow = VerificationTokensTable.update({ VerificationTokensTable.id eq id}){
                it[VerificationTokensTable.isUsed] = true
                it[VerificationTokensTable.updatedAt] = Clock.System.now()
            }
            updatedRow > 0
        }
    }
}