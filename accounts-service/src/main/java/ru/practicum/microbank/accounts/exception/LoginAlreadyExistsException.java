package ru.practicum.microbank.accounts.exception;

public class LoginAlreadyExistsException extends RuntimeException {
    public LoginAlreadyExistsException(String login) {
        super("Логин уже занят: " + login);
    }
}
