package ru.practicum.microbank.cash.event;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.practicum.microbank.cash.client.NotificationsClient;
import ru.practicum.microbank.cash.config.TestWebClientConfig;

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
     * Тест проверяет что события CashEvent обрабатываются в системе
     */
    @Test
    void onCashEvent_shouldSendNotification() {
        CashEvent event = new CashEvent(
                "CASH_PUT",
                "Пополнение счёта на 100 рублей"
        );

        eventPublisher.publishEvent(event);

        verify(notificationsClient, times(1)).sendNotification(any());

    }
}
