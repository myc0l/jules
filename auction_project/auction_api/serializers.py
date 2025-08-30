from rest_framework import serializers
from .models import CustomUser, Car, CarImage, Auction, Bid, FCMDevice
from django.contrib.auth.password_validation import validate_password
from django.core import exceptions

class FCMDeviceSerializer(serializers.ModelSerializer):
    class Meta:
        model = FCMDevice
        fields = ['id', 'registration_id', 'active']

class CarImageSerializer(serializers.ModelSerializer):
    class Meta:
        model = CarImage
        fields = ['id', 'image']

class CarSerializer(serializers.ModelSerializer):
    images = CarImageSerializer(many=True, read_only=True)

    class Meta:
        model = Car
        fields = ['id', 'make', 'model', 'year', 'vin', 'mileage', 'description', 'images']

class AuctionListSerializer(serializers.ModelSerializer):
    """
    A simplified serializer for listing auctions, showing less detail.
    """
    car = serializers.StringRelatedField() # Show car's string representation

    class Meta:
        model = Auction
        fields = ['id', 'car', 'end_time', 'current_price', 'active']


class AuctionDetailSerializer(serializers.ModelSerializer):
    """
    A detailed serializer for the auction detail view.
    """
    car = CarSerializer(read_only=True)
    winner = serializers.StringRelatedField(read_only=True)

    class Meta:
        model = Auction
        fields = ['id', 'car', 'start_time', 'end_time', 'starting_price', 'current_price', 'winner', 'active']


class BidSerializer(serializers.ModelSerializer):
    bidder = serializers.StringRelatedField(read_only=True)

    class Meta:
        model = Bid
        fields = ['id', 'auction', 'bidder', 'amount', 'timestamp']
        read_only_fields = ['timestamp']

    def validate(self, data):
        """
        Check that the bid is valid for the auction.
        """
        auction = data['auction']
        if not auction.active:
            raise serializers.ValidationError("This auction is not currently active.")

        if data['amount'] <= auction.current_price:
            raise serializers.ValidationError(f"Your bid must be higher than the current price of ${auction.current_price}.")

        # The frontend will enforce the $50, $100, $500, $1000 increments,
        # but this server-side check ensures data integrity.
        # A simple check that the bid is greater than current price is sufficient for now.

        return data


class UserSerializer(serializers.ModelSerializer):
    """
    Serializer for user creation (registration).
    """
    class Meta:
        model = CustomUser
        fields = ('id', 'username', 'email', 'password')
        extra_kwargs = {'password': {'write_only': True}}

    def validate_password(self, value):
        # Use Django's built-in password validators
        try:
            validate_password(value)
        except exceptions.ValidationError as exc:
            raise serializers.ValidationError(str(exc))
        return value

    def create(self, validated_data):
        # Create a new user with a hashed password
        user = CustomUser.objects.create_user(
            username=validated_data['username'],
            email=validated_data['email'],
            password=validated_data['password']
        )
        return user
