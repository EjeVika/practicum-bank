package ru.practicum.microbank.cash.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ru.practicum.microbank.cash.client.NotificationsClient;
import ru.practicum.microbank.cash.dto.NotificationRequest;

@Component
@Slf4j
public class NotificationEventListener {

    private final NotificationsClient notificationsClient;

    public NotificationEventListener(NotificationsClient notificationsClient) {
        this.notificationsClient = notificationsClient;
    }

    @EventListener
    public void onCashEvent(CashEvent event) {
        log.info("Обработка события CashEvent: {}", event);
        try {
            notificationsClient.sendNotification(new NotificationRequest(
                    event.actionType(),
                    event.message()
            ));
            log.info("Уведомление отправлено");
        } catch (Exception e) {
            log.error("Не удалось отправить уведомление: {}", event.message(), e);
        }
    }

//    @EventListener
//    public void onAnyEvent(Object event) {
//        log.info("Any event: {}", event.getClass());
//    }
}
