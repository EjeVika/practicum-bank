package ru.practicum.microbank.notifications.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.practicum.microbank.notifications.model.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
