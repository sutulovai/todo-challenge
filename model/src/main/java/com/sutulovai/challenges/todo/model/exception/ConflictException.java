package com.sutulovai.challenges.todo.model.exception;

import static com.sutulovai.challenges.todo.model.exception.ErrorCode.CONFLICT;

public final class ConflictException extends DomainException {

    public ConflictException(String message) {
        super(CONFLICT, message);
    }
}