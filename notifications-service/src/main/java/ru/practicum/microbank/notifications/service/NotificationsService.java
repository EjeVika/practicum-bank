package ru.practicum.microbank.notifications.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import ru.practicum.microbank.notifications.dto.NotificationRequest;
import ru.practicum.microbank.notifications.dto.NotificationResponse;

@Slf4j
@Service
public class NotificationsService {

    public NotificationResponse handleNotification(NotificationRequest request) {
        Assert.notNull(request, "request равен null");
        Assert.notNull(request.actionType(), "request.actionType равен null");
        Assert.notNull(request.message(), "request.message равен null");

        log.info("Получено уведомление о действии в системе. " +
                "Действие: \"{}\", Детали: \"{}\"", request.actionType().getDescription(), request.message());
        return new NotificationResponse(request.actionType(), request.message(),
                "Уведомление обработано успешно");
    }
}
