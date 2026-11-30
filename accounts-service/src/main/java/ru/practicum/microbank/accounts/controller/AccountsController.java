package ru.practicum.microbank.accounts.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.practicum.microbank.accounts.dto.*;
import ru.practicum.microbank.accounts.service.AccountService;

import java.util.List;

@RestController
@RequestMapping("/")
@Slf4j
@Validated
public class AccountsController {

    private final AccountService accountService;

    public AccountsController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/accounts/{login}")
    @PreAuthorize("hasRole('USER') && hasAuthority('accounts.access')")
    public AccountInfo getAccount(@NotBlank @PathVariable("login") String login) {
        log.trace("Найти по  логину {}", login);
        return accountService.findByLogin(login);
    }

    @GetMapping("/accounts")
    @PreAuthorize("hasRole('USER') && hasAuthority('accounts.access')")
    public List<AccountInfoShort> getAccountsInfoShort() {
        log.trace("Вернуть список счетов");

        return accountService.getAccountInfoShorts();
    }

    @PostMapping("/accounts")
    @PreAuthorize("hasRole('USER') && hasAuthority('accounts.access')")
    public AccountInfo createAccount(@Valid @RequestBody AccountInfoShort request) {
        log.trace("Создать счет и пользователя");
        AccountInfo accountInfo = accountService.createAccountAndUser(request);
        return accountInfo;
    }

    @PatchMapping("/accounts/{login}")
    @PreAuthorize("hasRole('USER') && hasAuthority('accounts.access')")
    public AccountInfo editAccount(@NotBlank @PathVariable("login") String login, @Valid @RequestBody UpdateAccountRequest request) {
        log.trace("Изменить пользователя");
        AccountInfo accountInfo = accountService.updateAccount(login, request);
        return accountInfo;
    }

    @PostMapping("/accounts/cash/{login}")
    @PreAuthorize("hasRole('SERVICE') && hasAuthority('accounts.access')")
    public UpdateBalanceResponse updateBalance(@NotBlank @PathVariable("login") String login, @Valid @RequestBody UpdateBalanceRequest request) {
        log.trace("Вызвался метод пополнения/снятия");
        return accountService.updateBalance(login, request);
    }

    @PostMapping("/accounts/transfer")
    @PreAuthorize("hasRole('SERVICE') && hasAuthority('accounts.access')")
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request) {
        log.trace("Вызвался метод перевода денег");
        return accountService.transfer(request);

    }
}
