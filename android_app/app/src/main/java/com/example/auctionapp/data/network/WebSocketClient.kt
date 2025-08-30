package com.example.auctionapp.data.network

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

/**
 * Manages the WebSocket connection for receiving real-time updates.
 */
class WebSocketClient {

    private var webSocket: WebSocket? = null
    private val client = OkHttpClient()

    // A channel to buffer incoming messages. Using a Channel ensures that
    // messages are processed sequentially and allows the collector to suspend
    // if it's not ready for the next message.
    private val _messages = Channel<String>(Channel.UNLIMITED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    private val listener = object : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            // This callback can be used to update connection status if needed.
            println("WebSocket: Connection Opened")
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            // When a message is received, try to send it to the channel.
            _messages.trySend(text)
        }

        override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
            webSocket.close(1000, null)
            _messages.close()
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            // Handle failure, e.g., by sending an error state through the channel.
            _messages.close(t)
        }
    }

    /**
     * Connects to the WebSocket endpoint for a specific auction.
     */
    fun connect(auctionId: Int) {
        val request = Request.Builder()
            .url("ws://10.0.2.2:8000/ws/auctions/$auctionId/")
            .build()
        webSocket = client.newWebSocket(request, listener)
    }

    /**
     * Closes the WebSocket connection.
     */
    fun disconnect() {
        webSocket?.close(1000, "Client disconnected")
    }
}
