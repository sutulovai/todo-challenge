package com.sutulovai.challenges.todo.model.exception;

import static com.sutulovai.challenges.todo.model.exception.ErrorCode.INVALID_UPDATE;
import static com.sutulovai.challenges.todo.model.exception.ErrorCode.VALIDATION_ERROR;

public final class ValidationException extends DomainException {

    private ValidationException(ErrorCode code, String message) {
        super(code, message);
    }

    public static ValidationException invalidUpdate(String message) {
        return new ValidationException(INVALID_UPDATE, message);
    }

    public static ValidationException validationException(String message) {
        return new ValidationException(VALIDATION_ERROR, message);
    }
}