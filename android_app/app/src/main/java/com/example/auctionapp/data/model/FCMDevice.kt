package com.example.auctionapp.data.model

import kotlinx.serialization.Serializable

/**
 * Represents the request body for registering a device's FCM token.
 */
@Serializable
data class FCMDeviceRequest(
    val registration_id: String
)

/**
 * Represents the response from the server after registering a device.
 */
@Serializable
data class FCMDeviceResponse(
    val id: Int,
    val registration_id: String,
    val active: Boolean
)
