from django.urls import path, include
from rest_framework.routers import DefaultRouter
from rest_framework.authtoken.views import obtain_auth_token
from .views import UserCreateView, AuctionViewSet, BidViewSet, FCMDeviceViewSet

# A router automatically generates the URL patterns for a viewset.
router = DefaultRouter()
router.register(r'auctions', AuctionViewSet, basename='auction')
router.register(r'bids', BidViewSet, basename='bid')
router.register(r'devices', FCMDeviceViewSet, basename='device')

# The API URLs are determined by the router.
# We also add explicit paths for registration and login.
urlpatterns = [
    path('register/', UserCreateView.as_view(), name='register'),
    path('login/', obtain_auth_token, name='api_token_auth'),  # Endpoint to obtain an auth token
    path('', include(router.urls)),
]
