package com.example.model

import com.example.utils.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class User(
    @Serializable(with = UUIDSerializer::class)
    val id: UUID,
    val name: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val membershipNumber: String,
    val isEmailVerified: Boolean,
    val isActive: Boolean,
    val createdAt: String,
    val updatedAt: String
)
