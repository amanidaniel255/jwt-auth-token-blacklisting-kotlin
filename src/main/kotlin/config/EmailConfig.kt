package com.example.config

import io.ktor.server.config.ApplicationConfig

object EmailConfig {
    lateinit var username: String
        private set
    lateinit var password: String
        private set
    lateinit var host: String
        private set
     var port: Int = 587
         private set
    lateinit var fromAddress: String
        private set
    lateinit var frontendBaseUrl: String
        private set
    fun init(config: ApplicationConfig){
        val emailConfig = config.config("email")
        username = emailConfig.property("username").getString()
        password = emailConfig.property("password").getString()
        host = emailConfig.property("host").getString()
        port = emailConfig.property("port").getString().toInt()
        fromAddress = emailConfig.property("fromAddress").getString()
        frontendBaseUrl = emailConfig.property("frontendBaseUrl").getString()
    }
}