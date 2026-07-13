package com.example.plugins

import com.example.dto.ApiResponseWrapper
import com.example.exceptions.ConflictException
import com.example.exceptions.ForbiddenException
import com.example.exceptions.NotFoundException
import com.example.exceptions.TooManyRequestsException
import com.example.exceptions.UnauthorizedException
import com.example.exceptions.ValidationException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import org.slf4j.LoggerFactory

fun Application.configureStatusPages() {
    val logger = LoggerFactory.getLogger("ErrorHandler")
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            logger.error("Unexpected error ${cause.message}, $cause")
                call.respond(
                    HttpStatusCode.InternalServerError,
                    ApiResponseWrapper<Unit>(
                        success = false,
                        message = "An unexpected error occurred, $cause"
                    )

                )
        }

        exception<ValidationException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ApiResponseWrapper<Unit>(
                    success = false,
                    message = "${cause.message}"
                )
            )
        }
        exception<UnauthorizedException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ApiResponseWrapper<Unit>(
                    success = false,
                    message = "${cause.message}"
                )
            )
        }
        exception<ForbiddenException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ApiResponseWrapper<Unit>(
                    success = false,
                    message = "${cause.message}"
                )
            )
        }
        exception<NotFoundException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ApiResponseWrapper<Unit>(
                    success = false,
                    message = "${cause.message}"
                )
            )
        }
        exception<ConflictException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ApiResponseWrapper<Unit>(
                    success = false,
                    message = "${cause.message}"
                )
            )
        }
        exception<TooManyRequestsException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ApiResponseWrapper<Unit>(
                    success = false,
                    message = "${cause.message}"
                )
            )
        }
    }
}
