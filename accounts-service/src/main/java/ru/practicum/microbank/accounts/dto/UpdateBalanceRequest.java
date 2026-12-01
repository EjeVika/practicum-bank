package ru.practicum.microbank.accounts.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record UpdateBalanceRequest(
        @NotNull
        @Positive(message = "Сумма должна быть больше 0")
        BigDecimal sum,
        @NotNull
        CashAction action
) {}
