package com.example.plugins

import com.example.controller.authController
import com.example.controller.healthController
import com.example.email.SmtpEmailService
import com.example.repository.RefreshTokenRepoImpl
import com.example.repository.UserRepoImpl
import com.example.repository.VerificationTokenRepoImpl
import com.example.service.AuthService
import io.github.flaxoos.ktor.server.plugins.ratelimiter.RateLimiting
import io.github.flaxoos.ktor.server.plugins.ratelimiter.implementations.TokenBucket
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlin.time.Duration.Companion.minutes

fun Application.configureRouting() {
    val userRepo = UserRepoImpl()
    val refreshTokenRepo = RefreshTokenRepoImpl()
    val verificationTokenRepo = VerificationTokenRepoImpl()
    val emailService = SmtpEmailService()
    val authService = AuthService(
        userRepo,
        refreshTokenRepo,
        verificationTokenRepo,
        emailService
    )
    routing {
        route("/api/v1"){
            healthController()
            route("/auth"){
                install(RateLimiting){
                    rateLimiter {
                        type = TokenBucket::class
                        rate = 1.minutes
                        capacity = 5
                    }
                    authController(authService)
                }
            }
        }
    }
}