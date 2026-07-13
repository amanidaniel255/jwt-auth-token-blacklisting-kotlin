package com.example

import com.example.config.DatabaseFactory
import com.example.plugins.configureRouting
import com.example.plugins.configureSerialization
import io.ktor.server.application.Application


@Suppress("unused")
fun Application.module(){

    DatabaseFactory.init(environment.config)
    configureSerialization()
    configureRouting()
}