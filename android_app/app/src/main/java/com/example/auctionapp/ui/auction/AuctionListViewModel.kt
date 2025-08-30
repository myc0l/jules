package com.example.auctionapp.ui.auction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auctionapp.data.model.AuctionListItem
import com.example.auctionapp.data.repository.AuctionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Represents the state of the Auction List UI.
 */
sealed class AuctionListUiState {
    object Loading : AuctionListUiState()
    data class Success(val auctions: List<AuctionListItem>) : AuctionListUiState()
    data class Error(val message: String) : AuctionListUiState()
}

class AuctionListViewModel : ViewModel() {

    private val auctionRepository = AuctionRepository()

    private val _uiState = MutableStateFlow<AuctionListUiState>(AuctionListUiState.Loading)
    val uiState: StateFlow<AuctionListUiState> = _uiState.asStateFlow()

    init {
        // Fetch auctions as soon as the ViewModel is created.
        fetchAuctions()
    }

    /**
     * Fetches the list of auctions from the repository and updates the UI state.
     */
    fun fetchAuctions() {
        viewModelScope.launch {
            _uiState.value = AuctionListUiState.Loading
            try {
                val response = auctionRepository.getAuctions()
                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = AuctionListUiState.Success(response.body()!!)
                } else {
                    _uiState.value = AuctionListUiState.Error("Error: ${response.message()}")
                }
            } catch (e: Exception) {
                _uiState.value = AuctionListUiState.Error("An error occurred: ${e.message}")
            }
        }
    }
}
