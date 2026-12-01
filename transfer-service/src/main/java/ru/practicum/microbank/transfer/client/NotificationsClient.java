package ru.practicum.microbank.transfer.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import ru.practicum.microbank.transfer.dto.NotificationRequest;
import ru.practicum.microbank.transfer.dto.NotificationResponse;


@Component
public class NotificationsClient {

    private final WebClient notificationsWebClient;

    public NotificationsClient(WebClient.Builder webClientBuilder,
                               @Value("${notifications.service.base-url}") String notificationsBaseUrl) {
        this.notificationsWebClient = webClientBuilder.baseUrl(notificationsBaseUrl).build();
    }

    public NotificationResponse sendNotification(NotificationRequest request) {
        return notificationsWebClient
                .post()
                .uri("/notify")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(NotificationResponse.class)
                .block();
    }

}
