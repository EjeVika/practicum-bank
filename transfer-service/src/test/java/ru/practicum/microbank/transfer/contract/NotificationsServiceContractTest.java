package ru.practicum.microbank.transfer.contract;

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
import ru.practicum.microbank.transfer.client.NotificationsClient;
import ru.practicum.microbank.transfer.config.TestWebClientConfig;
import ru.practicum.microbank.transfer.dto.NotificationRequest;
import ru.practicum.microbank.transfer.dto.NotificationResponse;

import static org.assertj.core.api.Assertions.assertThat;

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
    void notifyAboutTransferStub() {
        NotificationRequest request = new NotificationRequest(
                "TRANSFER",
                "Выполнен перевод 100 рублей со счета пользователя ivanov на счет пользователя sidorov"
        );
        NotificationResponse response = notificationsClient.sendNotification(request);

        assertThat(response.actionType()).isEqualTo("TRANSFER");
        assertThat(response.message()).isEqualTo("Выполнен перевод 100 рублей со счета пользователя ivanov на счет пользователя sidorov");
        assertThat(response.notificationResultMessage()).isEqualTo("Уведомление обработано успешно");
    }

}
