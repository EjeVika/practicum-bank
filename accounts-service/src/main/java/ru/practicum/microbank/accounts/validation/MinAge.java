package ru.practicum.microbank.accounts.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = MinAgeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface MinAge {
    String message() default "Возраст должен быть не менее {value} лет";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    int value();
}
