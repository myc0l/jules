package com.example.auctionapp.data.repository

import com.example.auctionapp.data.model.AuthToken
import com.example.auctionapp.data.model.LoginRequest
import com.example.auctionapp.data.model.RegisterRequest
import com.example.auctionapp.data.model.User
import com.example.auctionapp.data.network.ApiService
import com.example.auctionapp.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * A repository that handles authentication-related data operations.
 * It abstracts the data source (network API) from the ViewModels.
 */
class AuthRepository {

    private val apiService: ApiService = RetrofitClient.instance

    /**
     * Performs a login request.
     * Uses withContext(Dispatchers.IO) to run the network call on a background thread.
     */
    suspend fun login(loginRequest: LoginRequest): Response<AuthToken> {
        return withContext(Dispatchers.IO) {
            apiService.login(loginRequest)
        }
    }

    /**
     * Performs a registration request.
     * Uses withContext(Dispatchers.IO) to run the network call on a background thread.
     */
    suspend fun register(registerRequest: RegisterRequest): Response<User> {
        return withContext(Dispatchers.IO) {
            apiService.register(registerRequest)
        }
    }
}
