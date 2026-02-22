package co.istad.onesignal.notification;

import co.istad.onesignal.notification.dto.NotificationSendRequest;
import co.istad.onesignal.notification.dto.NotificationSendResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<NotificationSendResponse> send(@Valid @RequestBody NotificationSendRequest request) {
        return ResponseEntity.accepted().body(notificationService.send(request));
    }
}
