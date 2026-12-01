package ru.practicum.microbank.accounts.service;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import ru.practicum.microbank.accounts.AbstractIntegrationTest;
import ru.practicum.microbank.accounts.dto.*;
import ru.practicum.microbank.accounts.exception.AccountNotFoundException;
import ru.practicum.microbank.accounts.exception.LoginAlreadyExistsException;
import ru.practicum.microbank.accounts.exception.LowBalanceException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "accounts", "users");
    }

    @Test
    @DisplayName("Должен создавать нового пользователя и счет с нулевым балансом")
    void createAccountAndUser_ShouldCreateNewAccount() {
        var result = accountService.createAccountAndUser(
                new AccountInfoShort("new-user", "Новый Пользователь")
        );

        assertThat(result).isNotNull();
        assertThat(result.login()).isEqualTo("new-user");
        assertThat(result.balance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Должен создавать нового пользователя если в имени нет пробелов")
    void createAccountAndUser_NameWithoutSpace() {
        var result = accountService.createAccountAndUser(
                new AccountInfoShort("new-user", "Пользователь")
        );

        assertThat(result).isNotNull();
        assertThat(result.login()).isEqualTo("new-user");
        assertThat(result.name()).isEqualTo("Пользователь");
        assertThat(result.balance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Если логин уже занят выбрасываем исключение")
    void createAccountAndUser_WhenLoginExists_ShouldThrowException() {
        accountService.createAccountAndUser(new AccountInfoShort("existing", "Уже Существующий"));

        assertThatThrownBy(() ->
                accountService.createAccountAndUser(new AccountInfoShort("existing", "Другое Имя")))
                .isInstanceOf(LoginAlreadyExistsException.class)
                .hasMessageContaining("existing");
    }

    @Test
    @DisplayName("Должен успешно снимать деньги при достаточном балансе")
    void updateBalance_WhenWithdrawWithSufficientFunds_ShouldSucceed() {
        accountService.createAccountAndUser(new AccountInfoShort("user1", "User One"));
        accountService.updateBalance("user1", new UpdateBalanceRequest(new BigDecimal("1000.00"), CashAction.PUT));

        UpdateBalanceResponse response = accountService.updateBalance(
                "user1",
                new UpdateBalanceRequest(new BigDecimal("300.00"), CashAction.GET)
        );

        assertThat(response.resultBalance()).isEqualByComparingTo("700.00");
        assertThat(response.message()).contains("снято");
    }

    @Test
    @DisplayName("Должен выбрасывать LowBalanceException при попытке снять больше, чем есть")
    void updateBalance_WhenInsufficientFunds_ShouldThrowException() {
        accountService.createAccountAndUser(new AccountInfoShort("poor-user", "Просто Бедный"));
        accountService.updateBalance("poor-user", new UpdateBalanceRequest(new BigDecimal("100.00"), CashAction.PUT));

        assertThatThrownBy(() ->
                accountService.updateBalance("poor-user", new UpdateBalanceRequest(new BigDecimal("500.00"), CashAction.GET))
        ).isInstanceOf(LowBalanceException.class);
    }

    @Test
    @DisplayName("Должен выбрасывать AccountNotFoundException для несуществующего пользователя")
    void updateBalance_WhenUserNotFound_ShouldThrowException() {
        assertThatThrownBy(() ->
                accountService.updateBalance("ghost", new UpdateBalanceRequest(new BigDecimal("100.00"), CashAction.PUT))
        ).isInstanceOf(AccountNotFoundException.class);
    }

    @Test
    @DisplayName("Должен выбрасывать ConstraintViolationException если логин пуст")
    void findByLogin_WhenLoginIsBlank_ShouldThrowException() {
        assertThatThrownBy(() ->
                accountService.findByLogin("  ")
        ).isInstanceOf(ConstraintViolationException.class).hasMessageContaining("Логин не может быть пустым");
    }

    @Test
    @DisplayName("Должен выбрасывать ConstraintViolationException если возраст меньше 18")
    void updateAccount_WhenAgeIsLessThan18_ShouldThrowException() {
        assertThatThrownBy(() ->
                accountService.updateAccount("test-user",
                        new UpdateAccountRequest("Ivan Ivanov", LocalDate.now().minusYears(2)))
        ).isInstanceOf(ConstraintViolationException.class).hasMessageContaining("Возраст должен быть не менее 18 лет");
    }
}