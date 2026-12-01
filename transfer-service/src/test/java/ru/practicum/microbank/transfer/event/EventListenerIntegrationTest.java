package ru.practicum.microbank.transfer.event;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.practicum.microbank.transfer.client.NotificationsClient;
import ru.practicum.microbank.transfer.config.TestWebClientConfig;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("contract-test")
@Import(TestWebClientConfig.class)
class EventListenerIntegrationTest {

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @MockitoBean
    private NotificationsClient notificationsClient;

    /**
     * Тест проверяет что события TransferEvent обрабатываются в системе
     */
    @Test
    void onTransferEvent_shouldSendNotification() {
        TransferEvent event = new TransferEvent(
                "TRANSFER",
                "Перевод на 100 рублей"
        );

        eventPublisher.publishEvent(event);

        verify(notificationsClient, times(1)).sendNotification(any());

    }
}
