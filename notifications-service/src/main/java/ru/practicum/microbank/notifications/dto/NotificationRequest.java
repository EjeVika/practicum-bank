package ru.practicum.microbank.notifications.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotificationRequest(
        @NotNull(message = "Тип должен быть не пуст")
        ActionType actionType,
        @NotBlank(message = "Сообщение должно быть не пусто")
        String message
) {}
