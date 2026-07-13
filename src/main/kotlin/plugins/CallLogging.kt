package com.example.plugins

import io.ktor.server.application.*
import io.ktor.http.*
import io.ktor.server.plugins.callid.*
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import org.slf4j.event.Level
import java.util.UUID

fun Application.configureCallLogging() {
    install(CallId) {
        generate { UUID.randomUUID().toString() }
        verify { callId: String -> callId.isNotEmpty() }
    }
    install(CallLogging){
        level = Level.INFO
        callIdMdc("request-id")
        format {
            call ->
            val status = call.response.status()
            val method = call.request.httpMethod.value
            val path = call.request.path()
            val requestId = call.request.headers["X-Request-ID"] ?: "Unknown"
            "[$requestId] $method $path -> $status"
        }
    }
}