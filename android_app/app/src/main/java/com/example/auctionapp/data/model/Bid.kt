package com.example.auctionapp.data.model

import kotlinx.serialization.Serializable

/**
 * Represents the request body for placing a new bid.
 */
@Serializable
data class BidRequest(
    val auction: Int, // The ID of the auction being bid on
    val amount: String // The bid amount, serialized as a string
)

/**
 * Represents a bid object returned by the API after a successful bid.
 */
@Serializable
data class Bid(
    val id: Int,
    val auction: Int,
    val bidder: String, // The username of the bidder
    val amount: String,
    val timestamp: String // ISO 8601 date string
)
