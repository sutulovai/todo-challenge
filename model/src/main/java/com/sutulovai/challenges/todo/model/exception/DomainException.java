package com.sutulovai.challenges.todo.model.exception;


public abstract class DomainException extends RuntimeException {

    public final ErrorCode code;

    protected DomainException(ErrorCode code, String message) {
        super(message);
        this.code = code;
    }
}