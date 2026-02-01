package com.sutulovai.challenges.todo.core.config;

import com.fasterxml.jackson.databind.exc.InvalidTypeIdException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.sutulovai.challenges.todo.model.api.response.ApiErrorResponse;
import com.sutulovai.challenges.todo.model.exception.ConflictException;
import com.sutulovai.challenges.todo.model.exception.NotFoundException;
import com.sutulovai.challenges.todo.model.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static com.sutulovai.challenges.todo.model.exception.ErrorCode.VALIDATION_ERROR;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(NOT_FOUND)
    public ApiErrorResponse handleNotFound(NotFoundException ex) {
        log.info("Not found: {}", ex.getMessage());
        return ApiErrorResponse.from(ex);
    }

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(BAD_REQUEST)
    public ApiErrorResponse handleValidation(ValidationException ex) {
        log.warn("Validation error: {}", ex.getMessage());
        return ApiErrorResponse.from(ex);
    }

    @ExceptionHandler(ConflictException.class)
    @ResponseStatus(CONFLICT)
    public ApiErrorResponse handleConflict(ConflictException ex) {
        log.warn("Conflict error: {}", ex.getMessage());
        return ApiErrorResponse.from(ex);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(BAD_REQUEST)
    public ApiErrorResponse handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {

        Throwable cause = ex.getCause();

        if (cause instanceof InvalidTypeIdException invalidType) {
            log.warn("Invalid discriminator value: {}", invalidType.getTypeId());
            return new ApiErrorResponse(
                VALIDATION_ERROR.name(),
                "Invalid value for field 'type'"
            );
        }

        if (cause instanceof MismatchedInputException mismatched) {
            log.warn("Malformed JSON input: {}", mismatched.getOriginalMessage());
            return new ApiErrorResponse(
                VALIDATION_ERROR.name(),
                "Malformed request body"
            );
        }

        log.warn("Unreadable HTTP message", ex);
        return new ApiErrorResponse(
            VALIDATION_ERROR.name(),
            "Request body is not readable"
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(BAD_REQUEST)
    public ApiErrorResponse handleMethodArgumentNotValid(
        MethodArgumentNotValidException ex
    ) {
        String message = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .findFirst()
            .map(err -> err.getField() + ": " + err.getDefaultMessage())
            .orElse("Validation failed");

        log.warn("Bean validation failed: {}", message);

        return new ApiErrorResponse(
            VALIDATION_ERROR.name(),
            message
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(BAD_REQUEST)
    public ApiErrorResponse handleTypeMismatch(
        MethodArgumentTypeMismatchException ex
    ) {
        String message = "Invalid value for parameter '" + ex.getName() + "'";

        log.warn("{}: {}", message, ex.getValue());

        return new ApiErrorResponse(
            VALIDATION_ERROR.name(),
            message
        );
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(INTERNAL_SERVER_ERROR)
    public ApiErrorResponse handleUnexpected(Exception ex) {
        log.error("Unexpected server error", ex);
        return new ApiErrorResponse(
            "INTERNAL_ERROR",
            "Unexpected server error"
        );
    }
}
