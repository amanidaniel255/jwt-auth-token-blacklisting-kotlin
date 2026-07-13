package com.example.plugins

import io.ktor.server.application.*
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.auth.JwtConfig
import com.example.auth.TokenBlackList
import com.example.dto.ApiResponseWrapper
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.respond

fun Application.configureAuth() {

    authentication {
        jwt("jwt-auth") {
            realm = JwtConfig.realm
            verifier(JwtConfig.getVerifier())

            validate { credential ->

                val userId = credential.payload.getClaim("userId").asString()
                val role = credential.payload.getClaim("role").asString()
                val jti  = credential.payload.getClaim("jti").asString()
                if (userId == null || role == null || jti == null)
                    return@validate null
                if (TokenBlackList.isBlackListed(jti))
                    return@validate null
                JWTPrincipal(credential.payload)
            }
            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ApiResponseWrapper<Unit>(
                        success = false,
                        message = "Token is invalid missing or has been revoked!"
                    )
                )
            }
        }
    }
}