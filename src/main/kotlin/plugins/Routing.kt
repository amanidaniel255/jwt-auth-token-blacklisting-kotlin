package com.example.plugins

import com.example.controller.healthController
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        route("/api/v1"){
            healthController()
        }
    }
}