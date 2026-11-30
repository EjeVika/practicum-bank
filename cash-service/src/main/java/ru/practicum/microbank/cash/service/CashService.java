package ru.practicum.microbank.cash.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import ru.practicum.microbank.cash.client.AccountsClient;
import ru.practicum.microbank.cash.dto.CashAction;
import ru.practicum.microbank.cash.dto.NotificationRequest;
import ru.practicum.microbank.cash.dto.UpdateBalanceRequest;
import ru.practicum.microbank.cash.dto.UpdateBalanceResponse;
import ru.practicum.microbank.cash.event.CashEvent;

@Slf4j
@Service
@Validated
public class CashService {

    private final AccountsClient accountsClient;
    private final ApplicationEventPublisher eventPublisher;

    public CashService(AccountsClient accountsClient, ApplicationEventPublisher eventPublisher) {
        this.accountsClient = accountsClient;
        this.eventPublisher = eventPublisher;
    }

    public UpdateBalanceResponse updateBalance(@NotBlank String login, @Valid @NotNull UpdateBalanceRequest request) {
        UpdateBalanceResponse response = accountsClient.updateBalance(login, request);
        log.trace("Публикуется событие на отправку уведомления");
        eventPublisher.publishEvent(createCashEvent(login, request));
        return response;
    }

    private CashEvent createCashEvent(String login, UpdateBalanceRequest request) {
        if (CashAction.PUT.equals(request.action())) {
            return new CashEvent(
                    "DEPOSIT",
                    String.format("Внесено %s рублей на ЛС пользователя %s", request.sum().toPlainString(), login)
            );
        } else {
            return new CashEvent(
                    "WITHDRAW",
                    String.format("Снято %s рублей с ЛС пользователя %s", request.sum().toPlainString(), login)
            );
        }
    }
}
