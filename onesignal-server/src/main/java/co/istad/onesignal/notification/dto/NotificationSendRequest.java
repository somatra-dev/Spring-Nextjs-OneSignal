package co.istad.onesignal.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Map;

public record NotificationSendRequest(
        @NotBlank(message = "title is required")
        @Size(max = 100, message = "title must be at most 100 characters")
        String title,

        @NotBlank(message = "message is required")
        @Size(max = 1000, message = "message must be at most 1000 characters")
        String message,

        @Size(max = 2048, message = "url must be at most 2048 characters")
        String url,

        @Size(max = 2048, message = "chromeIcon must be at most 2048 characters")
        String chromeIcon,
        List<String> includedSegments,
        Map<String, Object> data
) {
}
