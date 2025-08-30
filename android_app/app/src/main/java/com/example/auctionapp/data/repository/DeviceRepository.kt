package com.example.auctionapp.data.repository

import com.example.auctionapp.data.model.FCMDeviceRequest
import com.example.auctionapp.data.model.FCMDeviceResponse
import com.example.auctionapp.data.network.ApiService
import com.example.auctionapp.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

class DeviceRepository {

    private val apiService: ApiService = RetrofitClient.instance

    suspend fun registerDevice(registrationId: String): Response<FCMDeviceResponse> {
        return withContext(Dispatchers.IO) {
            apiService.registerDevice(FCMDeviceRequest(registration_id = registrationId))
        }
    }
}
