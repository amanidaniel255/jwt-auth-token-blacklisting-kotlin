package com.example.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import com.example.model.UserRole
import io.ktor.server.config.ApplicationConfig
import org.jetbrains.exposed.v1.datetime.Date
import java.util.Date
import java.util.UUID

object JwtConfig {
   private lateinit var secret: String
   private lateinit var audience: String
   private lateinit var issuer: String
   lateinit var realm : String
       private set
    var accessTokenExpiresIn : Long = 0
        private set
    var refreshTokenExpiresIn : Long = 0
        private set


    fun init(config: ApplicationConfig){
        val jwtConfig = config.config("jwt")
        secret = jwtConfig.property("secret").getString()
        audience = jwtConfig.property("audience").getString()
        realm = jwtConfig.property("realm").getString()
        issuer = jwtConfig.property("issuer").getString()
        accessTokenExpiresIn = jwtConfig.property("accessTokenExpiresIn").getString().toLong()
        refreshTokenExpiresIn = jwtConfig.property("refreshTokenExpiresIn").getString().toLong()
    }
    fun generateAccessToken(userId: UUID, role: UserRole): String {
       return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("userId", userId.toString())
            .withClaim("role", role.name)
            .withClaim("jti", UUID.randomUUID().toString())
            .withIssuedAt(Date())
            .withExpiresAt(java.util.Date(System.currentTimeMillis() + accessTokenExpiresIn))
            .sign(Algorithm.HMAC256(secret))

    }

    fun getVerifier(): JWTVerifier = JWT
        .require(Algorithm.HMAC256(secret))
        .withIssuer(issuer)
        .withAudience(audience)
        .build()

}