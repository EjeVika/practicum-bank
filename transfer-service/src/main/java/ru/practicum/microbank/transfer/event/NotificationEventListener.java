package ru.practicum.microbank.transfer.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ru.practicum.microbank.transfer.client.NotificationsClient;
import ru.practicum.microbank.transfer.dto.NotificationRequest;


@Component
@Slf4j
public class NotificationEventListener {

    private final NotificationsClient notificationsClient;

    public NotificationEventListener(NotificationsClient notificationsClient) {
        this.notificationsClient = notificationsClient;
    }

    @EventListener
    public void onTransferEvent(TransferEvent event) {
        log.trace("Обработка события TransferEvent: {}", event);
        try {
            notificationsClient.sendNotification(new NotificationRequest(
                    event.actionType(),
                    event.message()
            ));
            log.info("Уведомление отправлено {}", event);
        } catch (Exception e) {
            log.error("Не удалось отправить уведомление: {}", event, e);
        }
    }
}
