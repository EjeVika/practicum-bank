package ru.practicum.microbank.transfer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull
        @Positive(message = "Сумма должна быть больше 0")
        BigDecimal sum,
        @NotBlank(message = "Логин toAccountLogin не может быть пустым")
        String toAccountLogin,
        @NotBlank(message = "Логин fromAccountLogin не может быть пустым")
        String fromAccountLogin
) {}