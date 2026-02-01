package com.sutulovai.challenges.todo.model.api.response;

import com.sutulovai.challenges.todo.model.exception.DomainException;

public record ApiErrorResponse(
    String code,
    String message
) {

    public static ApiErrorResponse from(DomainException ex) {
        return new ApiErrorResponse(
            ex.code.name(),
            ex.getMessage()
        );
    }
}
