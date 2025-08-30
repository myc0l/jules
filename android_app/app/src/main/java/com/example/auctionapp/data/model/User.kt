package com.example.auctionapp.data.model

import kotlinx.serialization.Serializable

/**
 * Represents a user object returned by the API upon successful registration.
 */
@Serializable
data class User(
    val id: Int,
    val username: String,
    val email: String
)
