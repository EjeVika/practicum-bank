package ru.practicum.microbank.cash.contract;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.reactive.function.client.WebClient;
import ru.practicum.microbank.cash.client.NotificationsClient;
import ru.practicum.microbank.cash.config.TestWebClientConfig;
import ru.practicum.microbank.cash.dto.*;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureStubRunner(
        ids = "ru.practicum.microbank:notifications-service:+:stubs:8882", // группа:артефакт:версия:классификатор:порт
        stubsMode = StubRunnerProperties.StubsMode.LOCAL
)
@ActiveProfiles("contract-test")
@Import(TestWebClientConfig.class)
public class NotificationsServiceContractTest {

    @Autowired
    private WebClient.Builder testWebClientBuilder;
    private NotificationsClient notificationsClient;

    @BeforeEach
    void setUp() {
        notificationsClient = new NotificationsClient(testWebClientBuilder, "http://localhost:8882");
    }

    @Test
    void notifyAboutDepositStub() {
        NotificationRequest request = new NotificationRequest(
                "deposit",
                "Внесено 100 рублей на ЛС пользователя ivanov"
        );
        NotificationResponse response = notificationsClient.sendNotification(request);

        assertThat(response.actionType()).isEqualTo("DEPOSIT");
        assertThat(response.message()).isEqualTo("Внесено 100 рублей на ЛС пользователя ivanov");
        assertThat(response.notificationResultMessage()).isEqualTo("Уведомление обработано успешно");
    }

}
