package ru.practicum.microbank.notifications.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import ru.practicum.microbank.notifications.dto.NotificationRequest;
import ru.practicum.microbank.notifications.dto.NotificationResponse;

@Slf4j
@Service
@Validated
public class NotificationsService {

    public NotificationResponse handleNotification(@NotNull @Valid NotificationRequest request) {
        log.info("Получено уведомление о действии в системе. " +
                "Действие: \"{}\", Детали: \"{}\"", request.actionType().getDescription(), request.message());
        return new NotificationResponse(request.actionType(), request.message(),
                "Уведомление обработано успешно");
    }
}
