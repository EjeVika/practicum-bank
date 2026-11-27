package ru.practicum.microbank.accounts.contract;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.reactive.function.client.WebClient;
import ru.practicum.microbank.accounts.client.NotificationsClient;
import ru.practicum.microbank.accounts.config.TestWebClientConfig;
import ru.practicum.microbank.accounts.dto.NotificationRequest;
import ru.practicum.microbank.accounts.dto.NotificationResponse;
import ru.practicum.microbank.accounts.repository.AccountRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.autoconfigure.exclude=" +
                        "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration," +
                        "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration," +
                        "org.springframework.boot.data.jpa.autoconfigure.JpaRepositoriesAutoConfiguration"
        })
@AutoConfigureStubRunner(
        ids = "ru.practicum.microbank:notifications-service:+:stubs:8882", // группа:артефакт:версия:классификатор:порт
        stubsMode = StubRunnerProperties.StubsMode.LOCAL
)
@ActiveProfiles("contract-test")
@Import(TestWebClientConfig.class)
public class NotificationsServiceContractTest {

    @Autowired
    @Qualifier("testGatewayWebClient")
    private WebClient gatewayClient;
    private NotificationsClient notificationsClient;

    @MockitoBean
    protected AccountRepository accountRepository;

    @BeforeEach
    void setUp() {
        notificationsClient = new NotificationsClient(gatewayClient);
    }

    @Test
    void notifyAboutAccountUpdateStub() {
        NotificationRequest request = new NotificationRequest(
                "ACCOUNT_INFO_UPDATED",
                "Изменены данные пользователя ivanov: имя - Ivan Ivanov, день рожденья - 1990-01-01"
        );
        NotificationResponse response = notificationsClient.sendNotification(request);

        assertThat(response.actionType()).isEqualTo("ACCOUNT_INFO_UPDATED");
        assertThat(response.message()).isEqualTo("Изменены данные пользователя ivanov: имя - Ivan Ivanov, день рожденья - 1990-01-01");
        assertThat(response.notificationResultMessage()).isEqualTo("Уведомление обработано успешно");
    }

}
