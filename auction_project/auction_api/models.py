from django.contrib.auth.models import AbstractUser
from django.db import models
from django.conf import settings

class CustomUser(AbstractUser):
    # We can add custom fields here in the future if needed, e.g., profile_picture, phone_number.
    pass

    def __str__(self):
        return self.username

class Car(models.Model):
    make = models.CharField(max_length=100)
    model = models.CharField(max_length=100)
    year = models.PositiveIntegerField()
    vin = models.CharField(max_length=17, unique=True, help_text="Vehicle Identification Number")
    mileage = models.PositiveIntegerField()
    description = models.TextField()

    def __str__(self):
        return f"{self.year} {self.make} {self.model} ({self.vin})"

class CarImage(models.Model):
    car = models.ForeignKey(Car, related_name='images', on_delete=models.CASCADE)
    image = models.ImageField(upload_to='car_images/')

    def __str__(self):
        return f"Image for {self.car.vin}"

class Auction(models.Model):
    car = models.OneToOneField(Car, on_delete=models.CASCADE, related_name='auction')
    start_time = models.DateTimeField()
    end_time = models.DateTimeField()
    starting_price = models.DecimalField(max_digits=10, decimal_places=2)
    # The current highest bid amount. It's initialized with the starting price.
    current_price = models.DecimalField(max_digits=10, decimal_places=2, blank=True)
    winner = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        related_name='won_auctions',
        on_delete=models.SET_NULL,
        null=True,
        blank=True
    )
    active = models.BooleanField(default=False, help_text="Indicates if the auction is currently accepting bids.")

    def save(self, *args, **kwargs):
        # Set the current price to the starting price if it's a new auction.
        if self.current_price is None:
            self.current_price = self.starting_price
        super().save(*args, **kwargs)

    def __str__(self):
        return f"Auction for {self.car} - Current Price: ${self.current_price}"

class Bid(models.Model):
    auction = models.ForeignKey(Auction, related_name='bids', on_delete=models.CASCADE)
    bidder = models.ForeignKey(settings.AUTH_USER_MODEL, related_name='bids', on_delete=models.CASCADE)
    amount = models.DecimalField(max_digits=10, decimal_places=2)
    timestamp = models.DateTimeField(auto_now_add=True)

    class Meta:
        ordering = ['-timestamp']

    def __str__(self):
        return f"Bid of ${self.amount} on {self.auction.car} by {self.bidder.username}"

class FCMDevice(models.Model):
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE, related_name="fcm_devices")
    registration_id = models.CharField(max_length=255, unique=True)
    active = models.BooleanField(default=True)
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return f"{self.user.username}'s device"
