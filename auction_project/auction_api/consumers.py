import json
from channels.generic.websocket import AsyncWebsocketConsumer

class AuctionConsumer(AsyncWebsocketConsumer):
    """
    A consumer that handles WebSocket connections for a specific auction.
    """
    async def connect(self):
        # Extract auction ID from the URL route.
        self.auction_id = self.scope['url_route']['kwargs']['auction_id']
        self.auction_group_name = f'auction_{self.auction_id}'

        # Add the client's channel to the auction-specific group.
        # This allows us to broadcast messages to all clients in this group.
        await self.channel_layer.group_add(
            self.auction_group_name,
            self.channel_name
        )

        # Accept the WebSocket connection.
        await self.accept()

    async def disconnect(self, close_code):
        # Remove the client's channel from the group upon disconnection.
        await self.channel_layer.group_discard(
            self.auction_group_name,
            self.channel_name
        )

    # This method is called when a message with type 'bid_update' is sent to the group.
    async def bid_update(self, event):
        """
        Receives a bid update event from the channel layer and forwards
        it to the client over the WebSocket connection.
        """
        message = event['message']

        # Send the message to the client.
        await self.send(text_data=json.dumps({
            'type': 'bid.update',
            'message': message
        }))
