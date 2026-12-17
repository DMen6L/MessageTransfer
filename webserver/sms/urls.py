from django.urls import path
from . import views


urlpatterns = [
    path("health/", views.health, name="health"),
    path("messages/", views.receive_message, name="receive-message"),
]
