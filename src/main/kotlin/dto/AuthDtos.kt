package com.example.dto

import com.example.model.UserRole
import com.example.utils.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class VerifyEmailRequest(
    val token: String
)

data class LogoutRequest(
    val refreshToken: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class ForgotPasswordRequest(
    val email: String
)
data class ResetPasswordRequest(
    val token: String,
    val newPassword: String
)
@Serializable
data class UserSummary(
    @Serializable(with = UUIDSerializer::class)
    val id: UUID,
    val name: String,
    val email: String,
    val role: UserRole,
    val membershipNumber: String
)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserSummary
)