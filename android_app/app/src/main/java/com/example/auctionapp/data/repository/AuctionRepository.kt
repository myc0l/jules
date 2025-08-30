package com.example.auctionapp.data.repository

import com.example.auctionapp.data.model.AuctionDetail
import com.example.auctionapp.data.model.AuctionListItem
import com.example.auctionapp.data.network.ApiService
import com.example.auctionapp.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

/**
 * A repository for fetching auction-related data.
 */
class AuctionRepository {

    private val apiService: ApiService = RetrofitClient.instance

    /**
     * Fetches a list of active auctions from the network.
     */
    suspend fun getAuctions(): Response<List<AuctionListItem>> {
        return withContext(Dispatchers.IO) {
            apiService.getAuctions()
        }
    }

    /**
     * Fetches the details for a single auction from the network.
     */
    suspend fun getAuctionDetails(auctionId: Int): Response<AuctionDetail> {
        return withContext(Dispatchers.IO) {
            apiService.getAuctionDetails(auctionId)
        }
    }
}
