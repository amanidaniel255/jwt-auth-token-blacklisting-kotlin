package com.example.repository

import com.example.model.User
import java.util.UUID

interface UserRepo {

    suspend fun findById(id: UUID): User?
    suspend fun findByEmail(email: String): User?
    suspend fun create(name: String, email: String, password: String, membershipNumber: String): User
    suspend fun checkEmailExists(email: String): Boolean
    suspend fun markVerified(userId: UUID): Boolean
    suspend fun updatePassword(userId: UUID, password: String): Boolean
    suspend fun nextMembershipSequence(): Long

}