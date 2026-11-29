package ru.practicum.microbank.notifications.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.practicum.microbank.notifications.AbstractIntegrationTest;
import ru.practicum.microbank.notifications.dto.ActionType;
import ru.practicum.microbank.notifications.dto.NotificationRequest;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationServiceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private NotificationService notificationService;

    @Test
    @DisplayName("Уведомление сохраняется в базу")
    void createAccountAndUser_ShouldCreateNewAccount() {
        var result = notificationService.handleNotification(
                new NotificationRequest(ActionType.DEPOSIT, "На счет test-user внесено 111 рублей")
        );

        assertThat(result).isNotNull();
        assertThat(result.actionType()).isEqualTo(ActionType.DEPOSIT);
        assertThat(result.message()).isEqualTo("На счет test-user внесено 111 рублей");
        assertThat(result.notificationResultMessage()).isEqualTo("Уведомление обработано успешно");
    }
}