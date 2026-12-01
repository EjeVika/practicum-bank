package ru.practicum.microbank.accounts.mapper;

import org.springframework.util.StringUtils;
import ru.practicum.microbank.accounts.model.User;

public class NameUtils {
    public static String extractFirstName(String name) {
        if (!StringUtils.hasText(name)) {
            return null;
        }
        String[] parts = name.trim().split("\\s+", 2);
        return parts.length > 1 ? parts[0] : null;
    }

    public static String extractLastName(String name) {
        if (!StringUtils.hasText(name)) {
            return null;
        }
        String[] parts = name.trim().split("\\s+", 2);
        return parts.length > 1 ? parts[1] : parts[0];
    }

    public static String combineName(User user) {
        if (user == null) {
            return null;
        }
        return combineName(user.getFirstName(), user.getLastName());
    }

    public static String combineName(String firstName, String lastName) {
        if (!StringUtils.hasText(firstName) && !StringUtils.hasText(lastName)) {
            return null;
        }
        if (!StringUtils.hasText(firstName)) {
            return lastName;
        }
        if (!StringUtils.hasText(lastName)) {
            return firstName;
        }
        return firstName + " " + lastName;
    }
}
