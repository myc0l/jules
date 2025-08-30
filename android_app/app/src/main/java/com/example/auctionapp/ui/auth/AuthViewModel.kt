package com.example.auctionapp.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auctionapp.data.model.ApiError
import com.example.auctionapp.data.model.LoginRequest
import com.example.auctionapp.data.model.RegisterRequest
import com.example.auctionapp.data.network.TokenManager
import com.example.auctionapp.data.repository.AuthRepository
import com.example.auctionapp.data.repository.DeviceRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

/**
 * Represents the various states of the authentication UI.
 */
sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val deviceRepository = DeviceRepository()
    private val json = Json { ignoreUnknownKeys = true }

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Public StateFlows for UI text fields to bind to
    val username = MutableStateFlow("")
    val email = MutableStateFlow("")
    val password = MutableStateFlow("")

    fun login() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val response = authRepository.login(LoginRequest(username.value, password.value))
                if (response.isSuccessful && response.body() != null) {
                    TokenManager.authToken = response.body()?.token
                    registerDeviceToken()
                    _uiState.value = AuthUiState.Success
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = parseError(errorBody)
                    _uiState.value = AuthUiState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error("Login failed: ${e.message}")
            }
        }
    }

    private fun registerDeviceToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                return@addOnCompleteListener
            }
            val token = task.result
            viewModelScope.launch {
                try {
                    deviceRepository.registerDevice(token)
                } catch (e: Exception) {
                    // silently fail for now
                }
            }
        }
    }

    fun register() {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val response = authRepository.register(RegisterRequest(username.value, email.value, password.value))
                if (response.isSuccessful) {
                    // Automatically log in after successful registration
                    login()
                } else {
                    val errorBody = response.errorBody()?.string()
                    val errorMessage = parseError(errorBody)
                    _uiState.value = AuthUiState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error("Registration failed: ${e.message}")
            }
        }
    }

    private fun parseError(errorBody: String?): String {
        if (errorBody == null) return "An unknown error occurred."
        return try {
            val apiError = json.decodeFromString<ApiError>(errorBody)
            // Combine all error messages into one string
            buildString {
                apiError.detail?.let { appendLine(it) }
                apiError.username?.let { appendLine("Username: ${it.joinToString() }") }
                apiError.email?.let { appendLine("Email: ${it.joinToString() }") }
                api_error.password?.let { appendLine("Password: ${it.joinToString() }") }
            }.ifEmpty { "Registration failed. Please check your input." }
        } catch (e: Exception) {
            "An unknown error occurred."
        }
    }
}
