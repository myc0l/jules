import os
from django.core.asgi import get_asgi_application
from channels.routing import ProtocolTypeRouter, URLRouter
from channels.auth import AuthMiddlewareStack
import auction_api.routing

os.environ.setdefault("DJANGO_SETTINGS_MODULE", "auction_project.settings")

# The ProtocolTypeRouter routes traffic based on its protocol (e.g., HTTP, WebSocket).
application = ProtocolTypeRouter({
    # Standard HTTP requests are handled by the default Django ASGI application.
    "http": get_asgi_application(),

    # WebSocket requests are handled by our custom routing.
    "websocket": AuthMiddlewareStack(  # AuthMiddlewareStack populates the connection's scope with the authenticated user.
        URLRouter(
            # The URLRouter directs WebSocket traffic to a specific consumer based on the URL path.
            auction_api.routing.websocket_urlpatterns
        )
    ),
})
