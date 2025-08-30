package com.example.auctionapp.data.network

import com.example.auctionapp.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @POST("api/register/")
    suspend fun register(@Body request: RegisterRequest): Response<User>

    @POST("api/login/")
    suspend fun login(@Body request: LoginRequest): Response<AuthToken>

    @GET("api/auctions/")
    suspend fun getAuctions(): Response<List<AuctionListItem>>

    @GET("api/auctions/{id}/")
    suspend fun getAuctionDetails(@Path("id") auctionId: Int): Response<AuctionDetail>

    @POST("api/bids/")
    suspend fun placeBid(@Body bidRequest: BidRequest): Response<Bid>

    @POST("api/devices/")
    suspend fun registerDevice(@Body device: FCMDeviceRequest): Response<FCMDeviceResponse>
}
