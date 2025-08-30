package com.example.auctionapp.data.network

/**
 * A simple in-memory token manager.
 * In a real-world application, this should be replaced with a more robust solution
 * that persists the token securely, for example, using EncryptedSharedPreferences.
 */
object TokenManager {
    var authToken: String? = null
}
