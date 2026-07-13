package com.example.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponseWrapper<T>(
    val success: Boolean,
    val message: String,
    val data: T ? = null
)
