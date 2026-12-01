package ru.practicum.microbank.transfer.contract;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.stubrunner.spring.AutoConfigureStubRunner;
import org.springframework.cloud.contract.stubrunner.spring.StubRunnerProperties;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.reactive.function.client.WebClient;
import ru.practicum.microbank.transfer.client.AccountsClient;
import ru.practicum.microbank.transfer.config.TestWebClientConfig;
import ru.practicum.microbank.transfer.dto.TransferRequest;
import ru.practicum.microbank.transfer.dto.TransferResponse;
import ru.practicum.microbank.transfer.exception.DownstreamAccountException;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureStubRunner(
        ids = "ru.practicum.microbank:accounts-service:+:stubs:8882", // группа:артефакт:версия:классификатор:порт
        stubsMode = StubRunnerProperties.StubsMode.LOCAL
)
@ActiveProfiles("contract-test")
@Import(TestWebClientConfig.class)
public class AccountsServiceContractTest {

    @Autowired
    private WebClient.Builder testWebClientBuilder;
    private AccountsClient accountsClient;

    @BeforeEach
    void setUp() {
        accountsClient = new AccountsClient(testWebClientBuilder, "http://localhost:8882");
    }

    @Test
    void transferSuccessStub() {

        TransferResponse response = accountsClient.transfer(
                new TransferRequest(BigDecimal.valueOf(1005, 1),
                        "sidorov",
                        "ivanov")
        );

        assertThat(response.fromAccountLogin()).isEqualTo("ivanov");
        assertThat(response.fromAccountBalance()).isEqualByComparingTo("100");
        assertThat(response.toAccountLogin()).isEqualTo("sidorov");
        assertThat(response.message()).isEqualTo("Переведено 100.5 рублей на счет sidorov");
    }

    @Test
    void transferToUnknownAccountStub() {
        assertThatThrownBy(() -> accountsClient.transfer(
                new TransferRequest(BigDecimal.valueOf(1005, 1),
                        "petrov",
                        "ivanov")))
                .isInstanceOf(DownstreamAccountException.class)
                .hasMessageContaining("Ошибка от accounts-service: 404");
    }

    @Test
    void transferWithLowBalanceStub() {
        assertThatThrownBy(() -> accountsClient.transfer(
                new TransferRequest(BigDecimal.valueOf(10000),
                        "sidorov",
                        "ivanov")))
                .isInstanceOf(DownstreamAccountException.class)
                .hasMessageContaining("Ошибка от accounts-service: 409");
    }

}
