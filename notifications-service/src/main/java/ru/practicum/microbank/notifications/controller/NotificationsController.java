package ru.practicum.microbank.notifications.controller;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.practicum.microbank.notifications.dto.NotificationRequest;
import ru.practicum.microbank.notifications.dto.NotificationResponse;
import ru.practicum.microbank.notifications.service.NotificationService;

@RestController
@RequestMapping("/")
public class NotificationsController {

    private final NotificationService notificationService;

    public NotificationsController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/notify")
    @PreAuthorize("hasRole('SERVICE') && hasAuthority('notifications.access')")
    public NotificationResponse handleNotification(@Valid @RequestBody NotificationRequest request) {
        return notificationService.handleNotification(request);
    }
}
