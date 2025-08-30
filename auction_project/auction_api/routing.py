from django.urls import path
from .consumers import AuctionConsumer

# This list defines the WebSocket URL patterns.
websocket_urlpatterns = [
    # This pattern matches URLs like "ws://<domain>/ws/auctions/123/"
    # and routes them to the AuctionConsumer.
    path("ws/auctions/<int:auction_id>/", AuctionConsumer.as_asgi()),
]
