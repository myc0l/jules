package com.example.auctionapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a simplified Auction object, as returned by the auction list endpoint.
 * This is suitable for display in a list.
 */
@Serializable
data class AuctionListItem(
    val id: Int,
    val car: String, // The backend serializer sends the car's __str__ representation
    @SerialName("end_time")
    val endTime: String, // ISO 8601 date string
    @SerialName("current_price")
    val currentPrice: String // The DecimalField is serialized as a string
)

/**
 * Represents a Car object with its full details, as returned by the auction detail endpoint.
 */
@Serializable
data class Car(
    val id: Int,
    val make: String,
    val model: String,
    val year: Int,
    val vin: String,
    val mileage: Int,
    val description: String,
    val images: List<CarImage>
)

/**
 * Represents a single car image.
 */
@Serializable
data class CarImage(
    val id: Int,
    val image: String // URL to the image
)

/**
 * Represents a detailed Auction object for the auction detail screen.
 */
@Serializable
data class AuctionDetail(
    val id: Int,
    val car: Car,
    @SerialName("start_time")
    val startTime: String,
    @SerialName("end_time")
    val endTime: String,
    @SerialName("starting_price")
    val startingPrice: String,
    @SerialName("current_price")
    val currentPrice: String,
    val winner: String?,
    val active: Boolean
)
