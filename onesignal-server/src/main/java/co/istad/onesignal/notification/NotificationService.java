package co.istad.onesignal.notification;

import co.istad.onesignal.notification.dto.NotificationSendRequest;
import co.istad.onesignal.notification.dto.NotificationSendResponse;

public interface NotificationService {

    NotificationSendResponse send(NotificationSendRequest request);
}
