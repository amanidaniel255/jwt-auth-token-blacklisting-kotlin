package com.example

import com.example.auth.JwtConfig
import com.example.config.DatabaseFactory
import com.example.config.EmailConfig
import com.example.plugins.configureAuth
import com.example.plugins.configureCallLogging
import com.example.plugins.configureRouting
import com.example.plugins.configureSerialization
import com.example.plugins.configureStatusPages
import io.ktor.server.application.Application


@Suppress("unused")
fun Application.module(){

    DatabaseFactory.init(environment.config)
    JwtConfig.init(environment.config)
    EmailConfig.init(environment.config)
    configureCallLogging()
    configureAuth()
    configureStatusPages()
    configureSerialization()
    configureRouting()
}