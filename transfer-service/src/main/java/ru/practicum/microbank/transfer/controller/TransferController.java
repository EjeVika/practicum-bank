package ru.practicum.microbank.transfer.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.practicum.microbank.transfer.client.AccountsClient;
import ru.practicum.microbank.transfer.client.NotificationsClient;
import ru.practicum.microbank.transfer.dto.NotificationRequest;
import ru.practicum.microbank.transfer.dto.TransferRequest;
import ru.practicum.microbank.transfer.dto.TransferResponse;
import ru.practicum.microbank.transfer.service.TransferService;

@RestController
@RequestMapping("/")
@Slf4j
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasRole('USER') && hasAuthority('transfer.access')")
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request) {
        log.trace("Вызвался метод перевода денег");
        return transferService.transfer(request);
    }
}
