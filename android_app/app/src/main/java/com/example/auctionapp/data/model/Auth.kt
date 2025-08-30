package com.example.auctionapp.data.model

import kotlinx.serialization.Serializable

/**
 * Data class for the login request body.
 */
@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

/**
 * Data class for the registration request body.
 */
@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

/**
 * Data class for the successful authentication response.
 */
@Serializable
data class AuthToken(
    val token: String
)

/**
 * A generic data class to represent error responses from the API.
 * This can be extended to include more fields if the API returns more structured errors.
 */
@Serializable
data class ApiError(
    val detail: String? = null,
    val username: List<String>? = null,
    val email: List<String>? = null,
    val password: List<String>? = null
)
