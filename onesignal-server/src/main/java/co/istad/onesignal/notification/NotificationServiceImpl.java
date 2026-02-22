package co.istad.onesignal.notification;

import co.istad.onesignal.notification.dto.NotificationSendRequest;
import co.istad.onesignal.notification.dto.NotificationSendResponse;
import com.onesignal.client.ApiException;
import com.onesignal.client.api.DefaultApi;
import com.onesignal.client.model.LanguageStringMap;
import com.onesignal.client.model.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final ObjectProvider<DefaultApi> apiProvider;

    @Value("${onesignal.app-id:}")
    private String appId;

    @Override
    public NotificationSendResponse send(NotificationSendRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        if (appId == null || appId.isBlank()) {
            throw new IllegalStateException("onesignal.app-id is not configured");
        }

        DefaultApi api = apiProvider.getIfAvailable();
        if (api == null) {
            throw new IllegalStateException("OneSignal client is not configured. Set onesignal.rest-api-key / REST_API_KEY");
        }

        Notification notification = buildNotification(request);

        try {
            Object response = api.createNotification(notification);
            return new NotificationSendResponse("Notification sent successfully", String.valueOf(response));
        } catch (ApiException e) {
            throw new OneSignalApiClientException(
                    e.getCode(),
                    e.getResponseBody(),
                    "OneSignal API call failed",
                    e
            );
        }
    }

    private Notification buildNotification(NotificationSendRequest request) {
        Notification notification = new Notification();
        notification.setAppId(appId);
        notification.setIsChrome(true);
        notification.setIsFirefox(true);
        notification.setIsSafari(true);
        notification.setIsAnyWeb(true);

        List<String> segments = request.includedSegments();
        notification.setIncludedSegments(segments == null || segments.isEmpty() ? List.of("All") : segments);

        LanguageStringMap headings = new LanguageStringMap();
        headings.en(request.title().trim());
        notification.setHeadings(headings);

        LanguageStringMap contents = new LanguageStringMap();
        contents.en(request.message().trim());
        notification.setContents(contents);

        if (request.url() != null && !request.url().isBlank()) {
            notification.setUrl(request.url().trim());
        }
        if (request.chromeIcon() != null && !request.chromeIcon().isBlank()) {
            notification.setChromeIcon(request.chromeIcon().trim());
        }
        Map<String, Object> data = request.data();
        if (data != null && !data.isEmpty()) {
            notification.setData(data);
        }
        return notification;
    }
}
