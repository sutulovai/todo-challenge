package com.sutulovai.challenges.todo.model.domain;

import static com.sutulovai.challenges.todo.model.exception.ValidationException.validationException;

public final class DomainPreconditions {

    private DomainPreconditions() {
    }

    public static void require(boolean condition, String message) {
        if (!condition) {
            throw validationException(message);
        }
    }
}