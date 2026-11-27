package ru.practicum.microbank.notifications.contract;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.microbank.notifications.dto.ActionType;
import ru.practicum.microbank.notifications.dto.NotificationRequest;
import ru.practicum.microbank.notifications.dto.NotificationResponse;
import ru.practicum.microbank.notifications.service.NotificationsService;

import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("contract-test")
public abstract class BaseNotificationsContractTest {

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected NotificationsService notificationsService;

    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);

        // update account test
        NotificationRequest updateAccountRequest = new NotificationRequest(
                ActionType.ACCOUNT_INFO_UPDATED,
                "Изменены данные пользователя ivanov: имя - Ivan Ivanov, день рожденья - 1990-01-01"
        );
        NotificationResponse updateAccountResponse = new NotificationResponse(
                ActionType.ACCOUNT_INFO_UPDATED,
                "Изменены данные пользователя ivanov: имя - Ivan Ivanov, день рожденья - 1990-01-01",
                "Уведомление обработано успешно"
        );
        when(notificationsService.handleNotification(updateAccountRequest)).thenReturn(updateAccountResponse);

        // unknown type test
        NotificationRequest unknownRequest = new NotificationRequest(
                ActionType.UNKNOWN,
                "Пользователь удален из системы"
        );
        NotificationResponse unknownResponse = new NotificationResponse(
                ActionType.UNKNOWN,
                "Пользователь удален из системы",
                "Уведомление обработано успешно"
        );
        when(notificationsService.handleNotification(unknownRequest)).thenReturn(unknownResponse);

        // deposit test
        NotificationRequest depositRequest = new NotificationRequest(
                ActionType.DEPOSIT,
                "Внесено 100 рублей на ЛС пользователя ivanov"
        );
        NotificationResponse depositResponse = new NotificationResponse(
                ActionType.DEPOSIT,
                "Внесено 100 рублей на ЛС пользователя ivanov",
                "Уведомление обработано успешно"
        );
        when(notificationsService.handleNotification(depositRequest)).thenReturn(depositResponse);

        // transfer test
        NotificationRequest transferRequest = new NotificationRequest(
                ActionType.TRANSFER,
                "Выполнен перевод 100 рублей со счета пользователя ivanov на счет пользователя sidorov"
        );
        NotificationResponse transferResponse = new NotificationResponse(
                ActionType.TRANSFER,
                "Выполнен перевод 100 рублей со счета пользователя ivanov на счет пользователя sidorov",
                "Уведомление обработано успешно"
        );
        when(notificationsService.handleNotification(transferRequest)).thenReturn(transferResponse);
    }
}
