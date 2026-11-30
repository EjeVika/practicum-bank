package ru.practicum.microbank.accounts.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.practicum.microbank.accounts.dto.*;
import ru.practicum.microbank.accounts.service.AccountService;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountsController.class)
class AccountsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AccountService accountService;

    @Test
    @WithMockUser(authorities = {"ROLE_USER", "accounts.access"})
    @DisplayName("GET /accounts/{login} — 200 и тело счёта")
    void getAccount_shouldReturnAccount() throws Exception {
        AccountInfo response = new AccountInfo("ivanov", "Иван", LocalDate.of(1990, 1, 1), BigDecimal.TEN);

        given(accountService.findByLogin("ivanov")).willReturn(response);

        mockMvc.perform(get("/accounts/{login}", "ivanov"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.login").value("ivanov"))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.birthday").value("1990-01-01"))
                .andExpect(jsonPath("$.balance").value(10));

        then(accountService).should().findByLogin("ivanov");
    }

    @Test
    @WithMockUser(authorities = {"ROLE_USER", "accounts.access"})
    @DisplayName("GET /accounts/{login} — 400 при пустом login")
    void getAccount_shouldReturn400_whenLoginBlank() throws Exception {
        mockMvc.perform(get("/accounts/{login}", " "))
                .andExpect(status().isBadRequest());

        then(accountService).should(never()).findByLogin(any());
    }

    @Test
    @DisplayName("GET /accounts/{login} — 401 без аутентификации")
    void getAccount_shouldReturn401_whenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/accounts/{login}", "ivanov"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(authorities = {"ROLE_USER", "accounts.access"})
    @DisplayName("GET /accounts — 200 и список счетов")
    void getAccountsInfoShort_shouldReturnList() throws Exception {
        List<AccountInfoShort> accounts = List.of(
                new AccountInfoShort("ivanov", "Иван"),
                new AccountInfoShort("petrov", "Пётр")
        );

        given(accountService.getAccountInfoShorts()).willReturn(accounts);

        mockMvc.perform(get("/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].login").value("ivanov"))
                .andExpect(jsonPath("$[1].login").value("petrov"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_USER", "accounts.access"})
    @DisplayName("GET /accounts — 200 и пустой список")
    void getAccountsInfoShort_shouldReturnEmptyList() throws Exception {
        given(accountService.getAccountInfoShorts()).willReturn(List.of());

        mockMvc.perform(get("/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_USER", "accounts.access"})
    @DisplayName("POST /accounts — 200 и созданный счёт")
    void createAccount_shouldReturnCreatedAccount() throws Exception {
        AccountInfoShort request = new AccountInfoShort("ivanov", "Иван");
        AccountInfo response = new AccountInfo("ivanov", "Иван", null, BigDecimal.ZERO);

        given(accountService.createAccountAndUser(any(AccountInfoShort.class)))
                .willReturn(response);

        mockMvc.perform(post("/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("ivanov"))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.birthday").value(nullValue()))
                .andExpect(jsonPath("$.balance").value(0));

        then(accountService).should().createAccountAndUser(any(AccountInfoShort.class));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_USER", "accounts.access"})
    @DisplayName("POST /accounts — 400 при невалидном теле")
    void createAccount_shouldReturn400_whenBodyInvalid() throws Exception {
        AccountInfoShort invalid = new AccountInfoShort("", "");

        mockMvc.perform(post("/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        then(accountService).should(never()).createAccountAndUser(any());
    }

    @Test
    @WithMockUser(authorities = {"ROLE_USER", "accounts.access"})
    @DisplayName("PATCH /accounts/{login} — 200 и обновлённый счёт")
    void editAccount_shouldReturnUpdatedAccount() throws Exception {
        UpdateAccountRequest request = new UpdateAccountRequest("Иван Иванов", LocalDate.of(1999, 10, 10));
        AccountInfo response = new AccountInfo("ivanov", "Иван Иванов", LocalDate.of(1999, 10, 10), BigDecimal.TEN);

        given(accountService.updateAccount(eq("ivanov"), any(UpdateAccountRequest.class)))
                .willReturn(response);

        mockMvc.perform(patch("/accounts/{login}", "ivanov")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("ivanov"))
                .andExpect(jsonPath("$.name").value("Иван Иванов"))
                .andExpect(jsonPath("$.birthday").value("1999-10-10"))
                .andExpect(jsonPath("$.balance").value(10));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_USER", "accounts.access"})
    @DisplayName("PATCH /accounts/{login} — 400 при невалидном теле")
    void editAccount_shouldReturn400_whenBodyInvalid() throws Exception {
        UpdateAccountRequest invalid = new UpdateAccountRequest("", null);

        mockMvc.perform(patch("/accounts/{login}", "ivanov")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        then(accountService).should(never()).updateAccount(any(), any());
    }

    @Test
    @WithMockUser(authorities = {"ROLE_SERVICE", "accounts.access"})
    @DisplayName("POST /accounts/cash/{login} — 200 и новый баланс")
    void updateBalance_shouldReturnNewBalance() throws Exception {
        UpdateBalanceRequest request =
                new UpdateBalanceRequest(new BigDecimal("100.50"), CashAction.PUT);
        UpdateBalanceResponse response = new UpdateBalanceResponse(
                "ivanov",
                new BigDecimal("110.50"),
                new BigDecimal("100.50"),
                CashAction.PUT,
                "Успех"
        );

        given(accountService.updateBalance(eq("ivanov"), any(UpdateBalanceRequest.class)))
                .willReturn(response);

        mockMvc.perform(post("/accounts/cash/{login}", "ivanov")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("ivanov"))
                .andExpect(jsonPath("$.resultBalance").value("110.5"))
                .andExpect(jsonPath("$.sum").value("100.5"))
                .andExpect(jsonPath("$.action").value("PUT"))
                .andExpect(jsonPath("$.message").value("Успех"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_SERVICE", "accounts.access"})
    @DisplayName("POST /accounts/cash/{login} — 400 при невалидном теле")
    void updateBalance_shouldReturn400_whenBodyInvalid() throws Exception {
        UpdateBalanceRequest invalid =
                new UpdateBalanceRequest(null, null);

        mockMvc.perform(post("/accounts/cash/{login}", "ivanov")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        then(accountService).should(never()).updateBalance(any(), any());
    }

    @Test
    @WithMockUser(authorities = {"ROLE_USER", "accounts.access"})
    @DisplayName("POST /accounts/cash/{login} — 403 для роли USER")
    void updateBalance_shouldReturn403_forUserRole() throws Exception {
        UpdateBalanceRequest request =
                new UpdateBalanceRequest(new BigDecimal("10"), CashAction.PUT);

        mockMvc.perform(post("/accounts/cash/{login}", "ivanov")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        then(accountService).should(never()).updateBalance(any(), any());
    }

    @Test
    @WithMockUser(authorities = {"ROLE_SERVICE", "accounts.access"})
    @DisplayName("POST /accounts/transfer — 200 и результат перевода")
    void transfer_shouldReturnTransferResponse() throws Exception {
        TransferRequest request =
                new TransferRequest(new BigDecimal("50.00"), "ivanov", "petrov");
        TransferResponse response =
                new TransferResponse(new BigDecimal("50.00"), "ivanov", new BigDecimal("150.00"),
                        "petrov", new BigDecimal("250.00"), "OK");

        given(accountService.transfer(any(TransferRequest.class))).willReturn(response);

        mockMvc.perform(post("/accounts/transfer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sum").value("50.0"))
                .andExpect(jsonPath("$.toAccountLogin").value("ivanov"))
                .andExpect(jsonPath("$.toAccountBalance").value("150.0"))
                .andExpect(jsonPath("$.fromAccountLogin").value("petrov"))
                .andExpect(jsonPath("$.fromAccountBalance").value("250.0"))
                .andExpect(jsonPath("$.message").value("OK"));
    }

    @Test
    @WithMockUser(authorities = {"ROLE_SERVICE", "accounts.access"})
    @DisplayName("POST /accounts/transfer — 400 при невалидном теле")
    void transfer_shouldReturn400_whenBodyInvalid() throws Exception {
        TransferRequest invalid = new TransferRequest(BigDecimal.ONE, "", "");

        mockMvc.perform(post("/accounts/transfer")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());

        then(accountService).should(never()).transfer(any());
    }

}