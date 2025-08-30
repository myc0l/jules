from rest_framework import viewsets, generics, permissions, status
from rest_framework.response import Response
from channels.layers import get_channel_layer
from asgiref.sync import async_to_sync
from django.conf import settings
from pyfcm import FCMNotification
from .models import Auction, Bid, CustomUser, FCMDevice
from .serializers import (
    AuctionListSerializer,
    AuctionDetailSerializer,
    BidSerializer,
    UserSerializer,
    FCMDeviceSerializer
)

class FCMDeviceViewSet(viewsets.ModelViewSet):
    """
    A viewset for registering FCM device tokens.
    """
    queryset = FCMDevice.objects.all()
    serializer_class = FCMDeviceSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        return FCMDevice.objects.filter(user=self.request.user)

    def perform_create(self, serializer):
        serializer.save(user=self.request.user)

class UserCreateView(generics.CreateAPIView):
    """
    A view for creating new users. Publicly accessible.
    """
    queryset = CustomUser.objects.all()
    serializer_class = UserSerializer
    permission_classes = [permissions.AllowAny]  # Allow any user (authenticated or not) to access this endpoint.

class AuctionViewSet(viewsets.ReadOnlyModelViewSet):
    """
    A read-only viewset for listing and retrieving active auctions.
    """
    queryset = Auction.objects.filter(active=True).select_related('car')
    permission_classes = [permissions.AllowAny]  # Anyone can view auctions.

    def get_serializer_class(self):
        """
        Return different serializers for list and detail views.
        """
        if self.action == 'list':
            return AuctionListSerializer
        return AuctionDetailSerializer

class BidViewSet(viewsets.ModelViewSet):
    """
    A viewset for creating and viewing bids.
    Only authenticated users can interact with this viewset.
    """
    serializer_class = BidSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        """
        This view should only return bids made by the currently authenticated user.
        """
        return Bid.objects.filter(bidder=self.request.user)

    def perform_create(self, serializer):
        """
        When a bid is created, set the bidder, update the auction price,
        broadcast the new bid, and send a push notification to the outbid user.
        """
        auction = serializer.validated_data['auction']
        previous_highest_bid = auction.bids.order_by('-timestamp').first()

        bid = serializer.save(bidder=self.request.user)

        auction.current_price = bid.amount
        auction.save()

        # Broadcast update via WebSocket
        channel_layer = get_channel_layer()
        async_to_sync(channel_layer.group_send)(
            f'auction_{auction.id}',
            {
                'type': 'bid_update',
                'message': {
                    'bidder': bid.bidder.username,
                    'amount': str(bid.amount),
                    'timestamp': bid.timestamp.isoformat(),
                }
            }
        )

        # Send push notification if someone was outbid
        if previous_highest_bid and previous_highest_bid.bidder != bid.bidder:
            self.send_outbid_notification(previous_highest_bid.bidder, auction)

    def send_outbid_notification(self, user, auction):
        devices = FCMDevice.objects.filter(user=user, active=True)
        if not devices:
            return

        push_service = FCMNotification(api_key=settings.FCM_API_KEY)
        registration_ids = [device.registration_id for device in devices]

        message_title = "You've been outbid!"
        message_body = f"Someone placed a higher bid on {auction.car}."

        push_service.notify_multiple_devices(
            registration_ids=registration_ids,
            message_title=message_title,
            message_body=message_body
        )
