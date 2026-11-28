package ru.practicum.microbank.accounts.service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import ru.practicum.microbank.accounts.AbstractIntegrationTest;
import ru.practicum.microbank.accounts.dto.AccountInfoShort;
import ru.practicum.microbank.accounts.model.Account;
import ru.practicum.microbank.accounts.repository.AccountRepository;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountVersionIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Должен выбрасывать ObjectOptimisticLockingFailureException при попытке сохранить ранее измененную копию account в бд")
    void updateAccount_WhenAccountAreadyChanged_ShouldThrowException() {
        accountService.createAccountAndUser(new AccountInfoShort("test-user", "Test Testov"));
        Account copy1 = accountRepository.findByLogin("test-user").orElseThrow();
        entityManager.detach(copy1); // отцепляем, чтобы вторая загрузка шла из БД

        Account copy2 = accountRepository.findByLogin("test-user").orElseThrow();
        entityManager.detach(copy2); // теперь обе копии "устаревшие" и независимые

        copy1.setBalance(new BigDecimal("110.00"));
        accountRepository.saveAndFlush(copy1);

        copy2.setBalance(new BigDecimal("120.00"));

        assertThatThrownBy(() -> accountRepository.saveAndFlush(copy2))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);

        Account result = accountRepository.findByLogin("test-user").orElseThrow();
        assertThat(result.getBalance()).isEqualByComparingTo("110.00");
        assertThat(result.getVersion()).isEqualTo(1L);
    }
}