package com.example.controller

import com.example.dto.ApiResponseWrapper
import com.example.dto.ForgotPasswordRequest
import com.example.dto.LoginRequest
import com.example.dto.LogoutRequest
import com.example.dto.RefreshRequest
import com.example.dto.RegisterRequest
import com.example.dto.ResetPasswordRequest
import com.example.dto.VerifyEmailRequest
import com.example.exceptions.UnauthorizedException
import com.example.service.AuthService
import com.example.utils.extractAccessTokenExpiresAt
import com.example.utils.extractAccessTokenJti
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post


fun Route.authController(service: AuthService){
    post("/register") {
        val request = call.receive<RegisterRequest>()
        service.register(request)
        call.respond(
            HttpStatusCode.Created,
            ApiResponseWrapper<Unit>(
                success = true,
                message = "Account created successfully, please check your email to verify and activate your account!"
            )
        )

    }
    post("/verify-email") {
        val request = call.receive<VerifyEmailRequest>()
        service.verifyEmail(request)
        call.respond(
            HttpStatusCode.OK,
            ApiResponseWrapper<Unit>(
                success = true,
                message = "Account verified successfully!"
            )
        )
    }
    post("/login") {
        val request = call.receive<LoginRequest>()
        val response = service.login(request)
        call.respond(
            HttpStatusCode.OK,
            ApiResponseWrapper(
                success = true,
                message = "Log in successful",
                data = response
            )
        )
    }
    post("/refresh") {
        val request = call.receive<RefreshRequest>()
        val response = service.refresh(request)
        call.respond(
            HttpStatusCode.OK,
            ApiResponseWrapper(
                success = true,
                message = "Token refreshed successfully!",
                data = response
            )
        )
    }
    post("/forgot-password") {
        val request = call.receive<ForgotPasswordRequest>()
        service.forgotPassword(request)
        call.respond(
            HttpStatusCode.OK,
            ApiResponseWrapper<Unit>(
                success = true,
                message = "A reset link has been sent, check your email"
            )
        )
    }
    post("/reset-password") {
        val request = call.receive<ResetPasswordRequest>()
        service.resetPassword(request)
        call.respond(
            HttpStatusCode.OK,
            ApiResponseWrapper<Unit>(
                success = true,
                message = "Password reset successful!"
            )
        )
    }
    authenticate("jwt-auth") {
        post("/logout") {
            val accessTokenJti = call.extractAccessTokenJti() ?: throw UnauthorizedException()
            val accessTokenExpiresAt = call.extractAccessTokenExpiresAt()
            val request = call.receive<LogoutRequest>()
            service.logout(
                request,
                accessTokenJti,
                accessTokenExpiresAt
            )
            call.respond(
                HttpStatusCode.OK,
                ApiResponseWrapper<Unit>(
                    success = true,
                    message = "Logged out successfully!"
                )
            )
        }
    }
}