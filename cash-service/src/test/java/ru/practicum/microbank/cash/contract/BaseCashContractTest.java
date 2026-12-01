package ru.practicum.microbank.cash.contract;

import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.microbank.cash.client.AccountsClient;
import ru.practicum.microbank.cash.client.NotificationsClient;
import ru.practicum.microbank.cash.dto.CashAction;
import ru.practicum.microbank.cash.dto.UpdateBalanceRequest;
import ru.practicum.microbank.cash.dto.UpdateBalanceResponse;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("contract-test")
public class BaseCashContractTest {

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected AccountsClient accountsClient;
    @MockitoBean
    protected NotificationsClient notificationsClient;

    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);

        when(accountsClient.updateBalance("ivanov",
                new UpdateBalanceRequest(BigDecimal.valueOf(1005, 1), CashAction.PUT)))
                .thenReturn(new UpdateBalanceResponse(
                        "ivanov",
                        BigDecimal.valueOf(2005, 1),
                        BigDecimal.valueOf(1005, 1),
                        CashAction.PUT,
                        "На счет успешно положено 100.5 рублей"
                ));

        when(accountsClient.updateBalance("sidorov",
                new UpdateBalanceRequest(BigDecimal.valueOf(1005, 1), CashAction.GET)))
                .thenReturn(new UpdateBalanceResponse(
                        "sidorov",
                        BigDecimal.valueOf(200),
                        BigDecimal.valueOf(1005, 1),
                        CashAction.GET,
                        "На счет успешно положено 100.5 рублей"
                ));

    }
}
