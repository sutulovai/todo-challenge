package com.sutulovai.challenges.todo.model.exception;

import java.util.UUID;

import static com.sutulovai.challenges.todo.model.exception.ErrorCode.NOT_FOUND;

public final class NotFoundException extends DomainException {

    private NotFoundException(ErrorCode code, String message) {
        super(code, message);
    }

    public static NotFoundException notFound(UUID id) {
        return new NotFoundException(
            NOT_FOUND,
            "Todo item not found: " + id
        );
    }
}