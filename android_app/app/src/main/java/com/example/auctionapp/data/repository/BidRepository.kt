package com.example.auctionapp.data.repository

import com.example.auctionapp.data.model.Bid
import com.example.auctionapp.data.model.BidRequest
import com.example.auctionapp.data.network.ApiService
import com.example.auctionapp.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * A repository for handling bid-related operations.
 */
class BidRepository {

    private val apiService: ApiService = RetrofitClient.instance

    /**
     * Places a new bid by calling the network API.
     * The auth token is added automatically by the AuthInterceptor in RetrofitClient.
     */
    suspend fun placeBid(bidRequest: BidRequest): Response<Bid> {
        return withContext(Dispatchers.IO) {
            apiService.placeBid(bidRequest)
        }
    }
}
