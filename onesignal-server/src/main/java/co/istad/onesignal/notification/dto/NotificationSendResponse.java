package co.istad.onesignal.notification.dto;

public record NotificationSendResponse(
        String message,
        String providerResponse
) {
}
