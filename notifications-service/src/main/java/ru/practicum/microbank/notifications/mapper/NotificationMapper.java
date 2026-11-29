package ru.practicum.microbank.notifications.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.practicum.microbank.notifications.dto.NotificationRequest;
import ru.practicum.microbank.notifications.dto.NotificationResponse;
import ru.practicum.microbank.notifications.model.Notification;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    @Mapping(target = "notificationResultMessage", constant = "Уведомление обработано успешно")
    NotificationResponse toResponseDto(Notification notification);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", expression = "java(java.time.OffsetDateTime.now())")
    Notification toEntity(NotificationRequest request);

}
