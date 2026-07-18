package com.example.utils

import com.example.exceptions.UnauthorizedException
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal


fun ApplicationCall.extractAccessTokenJti(): String {
    val principal = principal<JWTPrincipal>()
    val accessTokenJti = principal?.payload?.getClaim("jti")?.asString() ?: throw UnauthorizedException()
    return accessTokenJti
}

fun ApplicationCall.extractAccessTokenExpiresAt(): Long {
    val principal = principal<JWTPrincipal>()
    val accessTokenExpiresAt = principal?.payload?.expiresAt?.time ?: throw UnauthorizedException()
    return accessTokenExpiresAt
}