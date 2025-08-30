package com.example.auctionapp.ui.auction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auctionapp.data.model.AuctionDetail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuctionDetailScreen(
    auctionDetailViewModel: AuctionDetailViewModel // ViewModel is provided by the NavHost
) {
    val uiState by auctionDetailViewModel.uiState.collectAsState()
    val currentPrice by auctionDetailViewModel.currentPrice.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Auction Details") })
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is AuctionDetailUiState.Loading -> {
                    CircularProgressIndicator()
                }
                is AuctionDetailUiState.Success -> {
                    AuctionDetailContent(
                        auction = state.auction,
                        currentPrice = currentPrice ?: state.auction.currentPrice,
                        onBidPlaced = { increment ->
                            auctionDetailViewModel.placeBid(increment)
                        }
                    )
                }
                is AuctionDetailUiState.Error -> {
                    Text(text = state.message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AuctionDetailContent(
    auction: AuctionDetail,
    currentPrice: String,
    onBidPlaced: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // In a real app, this would use Coil or Glide to load the image from auction.car.images
        Box(
            modifier = Modifier
                .height(250.dp)
                .fillMaxWidth()
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            Text("Car Image Placeholder")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "${auction.car.year} ${auction.car.make} ${auction.car.model}", style = MaterialTheme.typography.headlineLarge)
        Text(text = "VIN: ${auction.car.vin}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Description", style = MaterialTheme.typography.titleMedium)
        Text(text = auction.car.description, style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(16.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Current Bid", style = MaterialTheme.typography.titleMedium)
        Text(text = "$$currentPrice", style = MaterialTheme.typography.headlineMedium)
        Text(text = "Auction ends at: ${auction.endTime}", style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.weight(1f)) // Pushes the buttons to the bottom

        Text("Place a bid:", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { onBidPlaced(50) }) { Text("+$50") }
            Button(onClick = { onBidPlaced(100) }) { Text("+$100") }
            Button(onClick = { onBidPlaced(500) }) { Text("+$500") }
            Button(onClick = { onBidPlaced(1000) }) { Text("+$1000") }
        }
    }
}
