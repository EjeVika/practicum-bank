package ru.practicum.microbank.accounts.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Testcontainers
@ActiveProfiles("test")
public class FlywayMigrationIntegrationTest{

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:17.5");

    @Autowired
    private AccountRepository accountRepository;

    @Test
    @DisplayName("Flyway миграции должны успешно применяться к тестовой БД")
    void flywayMigrations_ShouldBeAppliedSuccessfully() {
        assertThat(accountRepository.getAccountList()).hasSize(3);
    }
}
