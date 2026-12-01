package ru.practicum.microbank.accounts.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AccountNotFoundException.class)
    public ProblemDetail handleAccountNotFound(AccountNotFoundException e) {
        return getProblemDetail(e, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(LowBalanceException.class)
    public ProblemDetail handleLowBalance(LowBalanceException e) {
        return getProblemDetail(e, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException e) {
        return getProblemDetail(e, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(LoginAlreadyExistsException.class)
    public ProblemDetail handleLoginAlreadyExists(LoginAlreadyExistsException e) {
        return getProblemDetail(e, HttpStatus.CONFLICT);
    }

    private ProblemDetail getProblemDetail(Exception e, HttpStatus httpStatus) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                httpStatus,
                e.getLocalizedMessage()
        );
        problemDetail.setTitle(e.getLocalizedMessage());
        return problemDetail;
    }
}
