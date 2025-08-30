package com.example.auctionapp.data.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

/**
 * A singleton object responsible for creating and configuring the Retrofit instance.
 */
object RetrofitClient {

    // IMPORTANT: This IP address is for connecting to a backend running on the same machine
    // as the Android emulator. 10.0.2.2 is a special alias to the host loopback interface (127.0.0.1).
    // If the backend is hosted elsewhere, this URL must be changed.
    private const val BASE_URL = "http://10.0.2.2:8000/"

    // Configure the JSON parser to be lenient, which helps avoid crashes
    // if the API adds new fields that the app doesn't know about.
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    // Interceptor to add the Authorization header to requests.
    private val authInterceptor = Interceptor { chain ->
        val requestBuilder = chain.request().newBuilder()
        TokenManager.authToken?.let { token ->
            requestBuilder.addHeader("Authorization", "Token $token")
        }
        chain.proceed(requestBuilder.build())
    }

    // A logging interceptor to print network requests and responses to Logcat.
    // This is extremely useful for debugging.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    // A lazily-initialized Retrofit instance.
    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

        retrofit.create(ApiService::class.java)
    }
}
