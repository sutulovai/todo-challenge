package com.sutulovai.challenges.todo.model.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Schema(description = "Create todo item request")
public record CreateTodoRequest(

    @Schema(example = "Buy milk")
    @NotBlank
    String description,

    @Schema(example = "2024-03-10T12:00:00")
    LocalDateTime dueDate
) {
}