package ru.practicum.microbank.cash.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.microbank.cash.dto.UpdateBalanceRequest;
import ru.practicum.microbank.cash.dto.UpdateBalanceResponse;
import ru.practicum.microbank.cash.service.CashService;

@RestController
@RequestMapping("/")
@Slf4j
@Validated
public class CashController {

    private final CashService cashService;

    public CashController(CashService cashService) {
        this.cashService = cashService;
    }

    @PostMapping("/cash/{login}")
    @PreAuthorize("hasRole('USER') && hasAuthority('cash.access')")
    public UpdateBalanceResponse updateBalance(@NotBlank @PathVariable("login") String login,
                                               @Valid @RequestBody UpdateBalanceRequest request) {
        log.trace("Вызвался метод пополнения/снятия");
        return cashService.updateBalance(login, request);
    }
}
