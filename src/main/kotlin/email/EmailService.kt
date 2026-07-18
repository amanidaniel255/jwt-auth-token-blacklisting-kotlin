package com.example.email

interface EmailService {
    suspend fun sendVerificationEmail(to: String, name: String, token: String)
    suspend fun sendPasswordResetEmail(to: String, name: String, token: String)
}