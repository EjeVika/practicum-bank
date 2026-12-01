package ru.practicum.microbank.transfer.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import ru.practicum.microbank.transfer.client.AccountsClient;
import ru.practicum.microbank.transfer.dto.TransferRequest;
import ru.practicum.microbank.transfer.dto.TransferResponse;
import ru.practicum.microbank.transfer.event.TransferEvent;

@Slf4j
@Service
@Validated
public class TransferService {

    private final AccountsClient accountsClient;
    private final ApplicationEventPublisher eventPublisher;

    public TransferService(AccountsClient accountsClient, ApplicationEventPublisher eventPublisher) {
        this.accountsClient = accountsClient;
        this.eventPublisher = eventPublisher;
    }

    public TransferResponse transfer(@Valid @NotNull TransferRequest request) {
        TransferResponse response = accountsClient.transfer(request);
        log.trace("Публикуется событие на отправку уведомления TRANSFER");
        eventPublisher.publishEvent(new TransferEvent("TRANSFER",
                String.format("Выполнен перевод %s рублей со счета пользователя %s на счет пользователя %s",
                        request.sum().toPlainString(), request.fromAccountLogin(), request.toAccountLogin())));
        return response;
    }
}
