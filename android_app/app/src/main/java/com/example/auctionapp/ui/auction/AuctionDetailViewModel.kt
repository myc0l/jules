package com.example.auctionapp.ui.auction

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auctionapp.data.model.AuctionDetail
import com.example.auctionapp.data.model.BidRequest
import com.example.auctionapp.data.network.WebSocketClient
import com.example.auctionapp.data.repository.AuctionRepository
import com.example.auctionapp.data.repository.BidRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

@Serializable
data class BidUpdateMessage(
    val type: String,
    val message: BidUpdate
)

@Serializable
data class BidUpdate(
    val bidder: String,
    val amount: String,
    val timestamp: String
)

sealed class AuctionDetailUiState {
    object Loading : AuctionDetailUiState()
    data class Success(val auction: AuctionDetail) : AuctionDetailUiState()
    data class Error(val message: String) : AuctionDetailUiState()
}

class AuctionDetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val auctionId: Int = checkNotNull(savedStateHandle["auctionId"])
    private val auctionRepository = AuctionRepository()
    private val bidRepository = BidRepository()
    private val webSocketClient = WebSocketClient()
    private val json = Json { ignoreUnknownKeys = true }

    private val _uiState = MutableStateFlow<AuctionDetailUiState>(AuctionDetailUiState.Loading)
    val uiState: StateFlow<AuctionDetailUiState> = _uiState.asStateFlow()

    private val _currentPrice = MutableStateFlow<String?>(null)
    val currentPrice: StateFlow<String?> = _currentPrice.asStateFlow()

    init {
        fetchAuctionDetails()
        webSocketClient.connect(auctionId)
        listenForBidUpdates()
    }

    private fun fetchAuctionDetails() {
        viewModelScope.launch {
            _uiState.value = AuctionDetailUiState.Loading
            try {
                val response = auctionRepository.getAuctionDetails(auctionId)
                if (response.isSuccessful && response.body() != null) {
                    val auction = response.body()!!
                    _uiState.value = AuctionDetailUiState.Success(auction)
                    _currentPrice.value = auction.currentPrice
                } else {
                    _uiState.value = AuctionDetailUiState.Error("Failed to load auction details.")
                }
            } catch (e: Exception) {
                _uiState.value = AuctionDetailUiState.Error(e.message ?: "An unknown error occurred.")
            }
        }
    }

    private fun listenForBidUpdates() {
        viewModelScope.launch {
            webSocketClient.messages.collect { messageJson ->
                try {
                    val bidUpdateMessage = json.decodeFromString<BidUpdateMessage>(messageJson)
                    if (bidUpdateMessage.type == "bid.update") {
                        _currentPrice.value = bidUpdateMessage.message.amount
                    }
                } catch (e: Exception) {
                    // Could log the parsing error
                }
            }
        }
    }

    fun placeBid(increment: Int) {
        val lastPrice = _currentPrice.value?.toDoubleOrNull() ?: return
        val newBidAmount = lastPrice + increment

        viewModelScope.launch {
            try {
                bidRepository.placeBid(BidRequest(auctionId, newBidAmount.toString()))
                // No need to update UI here, WebSocket broadcast will handle it.
            } catch (e: Exception) {
                // Handle bidding error (e.g., show a toast/snackbar)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        webSocketClient.disconnect()
    }
}
