package com.sutulovai.challenges.todo.model.api.response;

import com.sutulovai.challenges.todo.model.domain.TodoStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record TodoResponse(
    UUID id,
    String description,
    TodoStatus status,
    LocalDateTime createdAt,
    LocalDateTime dueDate,
    LocalDateTime doneAt,
    long version
) {
}