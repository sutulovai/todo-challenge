package com.sutulovai.challenges.todo.model.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;

import static com.sutulovai.challenges.todo.model.api.request.TodoUpdateType.CHANGE_DESCRIPTION;

@Schema(
    name = "ChangeDescriptionRequest",
    description = "Change todo description"
)
public record ChangeDescriptionRequest(

    @Schema(example = "New description")
    @NotEmpty
    String description
) implements TodoUpdateRequest {

    @Override
    public TodoUpdateType type() {
        return CHANGE_DESCRIPTION;
    }
}
