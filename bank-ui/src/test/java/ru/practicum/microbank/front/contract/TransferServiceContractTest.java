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
import ru.practicum.microbank.front.client.TransferClient;
import ru.practicum.microbank.front.config.TestWebClientConfig;
import ru.practicum.microbank.front.model.TransferRequest;
import ru.practicum.microbank.front.model.TransferResponse;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureStubRunner(
        ids = "ru.practicum.microbank:transfer-service:+:stubs:8882", // группа:артефакт:версия:классификатор:порт
        stubsMode = StubRunnerProperties.StubsMode.LOCAL
)
@ActiveProfiles("contract-test")
@Import(TestWebClientConfig.class)
public class TransferServiceContractTest {

    @Autowired
    @Qualifier("testGatewayWebClient")
    private WebClient gatewayClient;
    private TransferClient transferClient;

    @BeforeEach
    void setUp() {
        transferClient = new TransferClient(gatewayClient);
    }

    @Test
    void transferSuccessStub() {

        TransferResponse response = transferClient.transfer(
                new TransferRequest(BigDecimal.valueOf(1005, 1),
                        "sidorov",
                        "ivanov")
        );

        assertThat(response.fromAccountLogin()).isEqualTo("ivanov");
        assertThat(response.fromAccountBalance()).isEqualByComparingTo("100");
        assertThat(response.toAccountLogin()).isEqualTo("sidorov");
        assertThat(response.message()).isEqualTo("Переведено 100.5 рублей на счет sidorov");
    }

}
