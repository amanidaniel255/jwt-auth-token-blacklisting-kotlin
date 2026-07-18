package com.example.repository

import com.example.database.UserTable
import com.example.model.User
import com.example.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import java.util.UUID
import kotlin.time.Clock

class UserRepoImpl: UserRepo {
    override suspend fun findById(id: UUID): User? = withContext(Dispatchers.IO) {
        transaction {
            UserTable
                .selectAll()
                .where { UserTable.id eq id }
                .map { it.toUser() }
                .singleOrNull()
        }
    }

    override suspend fun findByEmail(email: String): User? = withContext(Dispatchers.IO) {
        transaction {
            UserTable
                .selectAll()
                .where { UserTable.email eq email }
                .map { it.toUser() }
                .singleOrNull()
        }
    }

    override suspend fun create(
        name: String,
        email: String,
        password: String,
        membershipNumber: String
    ): User = withContext(Dispatchers.IO) {
        transaction {
           val insertedRow = UserTable.insert {
               it[UserTable.name] = name
               it[UserTable.email] = email
               it[UserTable.password] = password
               it[UserTable.membershipNumber] = membershipNumber
               it[UserTable.role] = UserRole.MEMBER.name
               it[UserTable.isActive] = true
               it[UserTable.isEmailVerified] = false
               it[UserTable.createdAt] = Clock.System.now()
               it[UserTable.updatedAt] = Clock.System.now()

           }
            User(
                id = insertedRow[UserTable.id].value,
                name = insertedRow[UserTable.name],
                email = insertedRow[UserTable.email],
                password = insertedRow[UserTable.password],
                role = UserRole.valueOf(insertedRow[UserTable.role]),
                membershipNumber = insertedRow[UserTable.membershipNumber],
                isActive = insertedRow[UserTable.isActive],
                isEmailVerified = insertedRow[UserTable.isEmailVerified],
                createdAt = insertedRow[UserTable.createdAt].toString(),
                updatedAt = insertedRow[UserTable.updatedAt].toString()
            )
        }
    }

    override suspend fun checkEmailExists(email: String): Boolean = withContext(Dispatchers.IO) {
        transaction {
            UserTable
                .selectAll()
                .where { UserTable.email eq email }
                .count() > 0
        }
    }

    override suspend fun markVerified(userId: UUID): Boolean = withContext(Dispatchers.IO) {
        transaction {
            val updatedRow = UserTable.update({ UserTable.id eq userId}){
                it[UserTable.isEmailVerified] = true
                it[UserTable.updatedAt] = Clock.System.now()
            }
            updatedRow > 0
        }
    }

    override suspend fun updatePassword(userId: UUID, password: String): Boolean = withContext(Dispatchers.IO) {
        transaction {
            val updatedRow = UserTable.update({ UserTable.id eq userId}){
                it[UserTable.password] = password
                it[UserTable.updatedAt] = Clock.System.now()
            }
            updatedRow > 0
        }
    }

    override suspend fun nextMembershipSequence(): Long =  withContext(Dispatchers.IO) {
        transaction {
            exec(
                "SELECT nextval('membership_sequence_no')"){
                resultSet ->
                resultSet.next()
                resultSet.getLong(1)
            } ?: throw IllegalStateException("Failed to get the next membership!")

        }
    }

    private fun ResultRow.toUser() = User(
        id = this[UserTable.id].value,
        name = this[UserTable.name],
        email = this[UserTable.email],
        password = this[UserTable.password],
        membershipNumber = this[UserTable.membershipNumber],
        role = UserRole.valueOf(this[UserTable.role]),
        isActive = this[UserTable.isActive],
        isEmailVerified = this[UserTable.isEmailVerified],
        createdAt = this[UserTable.createdAt].toString(),
        updatedAt = this[UserTable.updatedAt].toString()
    )
}