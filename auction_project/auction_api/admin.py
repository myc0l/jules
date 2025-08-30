from django.contrib import admin
from django.contrib.auth.admin import UserAdmin
from .models import CustomUser, Car, CarImage, Auction, Bid

class CarImageInline(admin.TabularInline):
    model = CarImage
    extra = 1  # Allows adding one extra image form on the car admin page

@admin.register(Car)
class CarAdmin(admin.ModelAdmin):
    list_display = ('make', 'model', 'year', 'vin')
    search_fields = ('make', 'model', 'vin')
    inlines = [CarImageInline]

@admin.register(Auction)
class AuctionAdmin(admin.ModelAdmin):
    list_display = ('car', 'start_time', 'end_time', 'current_price', 'winner', 'active')
    list_filter = ('active', 'start_time', 'end_time')
    search_fields = ('car__vin', 'car__make', 'car__model')
    # Fields like current_price and winner are updated programmatically, so they should be read-only here.
    readonly_fields = ('current_price', 'winner')

@admin.register(Bid)
class BidAdmin(admin.ModelAdmin):
    list_display = ('auction', 'bidder', 'amount', 'timestamp')
    search_fields = ('auction__car__vin', 'bidder__username')
    # Bids should be immutable from the admin to preserve auction integrity.
    readonly_fields = ('auction', 'bidder', 'amount', 'timestamp')

# Register the custom user model using the standard UserAdmin for a familiar interface.
admin.site.register(CustomUser, UserAdmin)
