package com.example.controller

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

@Serializable
data class HealthResponse(
    val status: String,
    val database: String,
    val version: String = "1.0.0"
        )

fun Route.healthController(){
        get("health") {
            val databaseStatus = try {
               transaction {
                   exec("SELECT 1")
               }
                "UP"
            }catch (e: Exception){
                "DOWN"
            }
            val overallStatus = if (databaseStatus == "UP") "UP" else "DOWN"
            call.respond(
                HttpStatusCode.OK,
                HealthResponse(
                    status = overallStatus,
                    database = databaseStatus
                )
            )
        }

}