package ru.practicum.microbank.accounts.dto;

import jakarta.validation.constraints.NotBlank;
import ru.practicum.microbank.accounts.validation.MinAge;

import java.time.LocalDate;

public record UpdateAccountRequest(
        @NotBlank(message = "ФИО не может быть пустым")
        String name,
        @MinAge(18)
        LocalDate birthday
) {}
