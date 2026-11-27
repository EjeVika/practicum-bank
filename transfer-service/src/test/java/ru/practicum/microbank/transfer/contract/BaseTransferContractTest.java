package ru.practicum.microbank.transfer.contract;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.microbank.transfer.client.AccountsClient;
import ru.practicum.microbank.transfer.client.NotificationsClient;
import ru.practicum.microbank.transfer.dto.TransferRequest;
import ru.practicum.microbank.transfer.dto.TransferResponse;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("contract-test")
public class BaseTransferContractTest {

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected AccountsClient accountsClient;
    @MockitoBean
    protected NotificationsClient notificationsClient;

    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);

        when(accountsClient.transfer(new TransferRequest(
                BigDecimal.valueOf(1005, 1),
                "sidorov",
                "ivanov")))
                .thenReturn(new TransferResponse(
                        BigDecimal.valueOf(1005, 1),
                        "sidorov",
                        "ivanov",
                        BigDecimal.valueOf(100),
                        "Переведено 100.5 рублей на счет sidorov"));
    }
}
