package ru.practicum.microbank.accounts.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ru.practicum.microbank.accounts.client.NotificationsClient;
import ru.practicum.microbank.accounts.dto.NotificationRequest;

@Component
@Slf4j
public class NotificationEventListener {

    private final NotificationsClient notificationsClient;

    public NotificationEventListener(NotificationsClient notificationsClient) {
        this.notificationsClient = notificationsClient;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAccountsEvent(AccountsEvent event) {
        log.info("Обработка события AccountsEvent: {}", event);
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
}
