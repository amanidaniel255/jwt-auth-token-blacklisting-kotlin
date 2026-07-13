package com.example.exceptions

//400 bad request
class ValidationException(message: String): Exception(message)

//401 unauthorized
class UnauthorizedException(message: String = "Unauthorized!"): Exception(message)

//403 forbidden
class ForbiddenException(message: String = "You do not have permission to perform this action!"): Exception(message)

//404 not found
class NotFoundException(message: String): Exception(message)

//429 too many request
class TooManyRequestsException(message: String): Exception(message)

//409 conflict exception
class ConflictException(message: String): Exception(message)