package ru.practicum.microbank.accounts.dto;

import jakarta.validation.constraints.NotBlank;

public record AccountInfoShort(
        @NotBlank(message = "Логин не может быть пустым")
        String login,
        @NotBlank(message = "ФИО не может быть пустым")
        String name
) {}
