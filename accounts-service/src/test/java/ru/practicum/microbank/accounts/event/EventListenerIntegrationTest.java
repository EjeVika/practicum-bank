package ru.practicum.microbank.accounts.event;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.practicum.microbank.accounts.AbstractIntegrationTest;
import ru.practicum.microbank.accounts.client.NotificationsClient;
import ru.practicum.microbank.accounts.dto.AccountInfoShort;
import ru.practicum.microbank.accounts.service.AccountService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class EventListenerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private AccountService accountService;

    @MockitoBean
    private NotificationsClient notificationsClient;

    /**
     * Тест проверяет что отправляется уведомление при создании аккаунта
     */
    @Test
    void onAccountCreate_shouldSendNotification() {
        AccountInfoShort request = new AccountInfoShort("ivanov", "Иван");

        accountService.createAccountAndUser(request);

        verify(notificationsClient, times(1)).sendNotification(any());

    }
}
