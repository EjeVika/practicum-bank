package ru.practicum.microbank.notifications.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import ru.practicum.microbank.notifications.dto.NotificationRequest;
import ru.practicum.microbank.notifications.dto.NotificationResponse;
import ru.practicum.microbank.notifications.mapper.NotificationMapper;
import ru.practicum.microbank.notifications.model.Notification;
import ru.practicum.microbank.notifications.repository.NotificationRepository;

@Slf4j
@Service
@Validated
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    public NotificationService(NotificationRepository notificationRepository, NotificationMapper notificationMapper) {
        this.notificationRepository = notificationRepository;
        this.notificationMapper = notificationMapper;
    }

    public NotificationResponse handleNotification(@NotNull @Valid NotificationRequest request) {
        log.info("Получено уведомление о действии в системе. " +
                "Действие: \"{}\", Детали: \"{}\"", request.actionType().getDescription(), request.message());

        Notification notification = notificationRepository.saveAndFlush(notificationMapper.toEntity(request));

        return notificationMapper.toResponseDto(notification);
    }
}
