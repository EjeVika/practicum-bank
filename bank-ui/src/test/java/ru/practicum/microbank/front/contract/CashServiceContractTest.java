package ru.practicum.microbank.front.contract;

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
import ru.practicum.microbank.front.client.CashClient;
import ru.practicum.microbank.front.config.TestWebClientConfig;
import ru.practicum.microbank.front.model.CashAction;
import ru.practicum.microbank.front.model.UpdateBalanceRequest;
import ru.practicum.microbank.front.model.UpdateBalanceResponse;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureStubRunner(
        ids = "ru.practicum.microbank:cash-service:+:stubs:8882", // группа:артефакт:версия:классификатор:порт
        stubsMode = StubRunnerProperties.StubsMode.LOCAL
)
@ActiveProfiles("contract-test")
@Import(TestWebClientConfig.class)
public class CashServiceContractTest {

    @Autowired
    @Qualifier("testGatewayWebClient")
    private WebClient gatewayClient;
    private CashClient cashClient;

    @BeforeEach
    void setUp() {
        cashClient = new CashClient(gatewayClient);
    }

    @Test
    void depositToAccountSuccessStub() {

        UpdateBalanceResponse response = cashClient.updateBalance("ivanov",
                new UpdateBalanceRequest(BigDecimal.valueOf(1005, 1), CashAction.PUT));

        assertThat(response.login()).isEqualTo("ivanov");
        assertThat(response.resultBalance()).isEqualByComparingTo("200.5");
        assertThat(response.sum()).isEqualByComparingTo("100.5");
        assertThat(response.action()).isEqualTo(CashAction.PUT);
        assertThat(response.message()).isEqualTo("На счет успешно положено 100.5 рублей");
    }

    @Test
    void withdrawFromAccountSuccessStub() {

        UpdateBalanceResponse response = cashClient.updateBalance("sidorov",
                new UpdateBalanceRequest(BigDecimal.valueOf(1005, 1), CashAction.GET));

        assertThat(response.login()).isEqualTo("sidorov");
        assertThat(response.resultBalance()).isEqualByComparingTo("200.");
        assertThat(response.sum()).isEqualByComparingTo("100.5");
        assertThat(response.action()).isEqualTo(CashAction.GET);
        assertThat(response.message()).isEqualTo("На счет успешно положено 100.5 рублей");
    }

}
