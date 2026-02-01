package com.sutulovai.challenges.todo.model.api.request;

import com.sutulovai.challenges.todo.model.domain.TodoStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import static com.sutulovai.challenges.todo.model.api.request.TodoUpdateType.CHANGE_STATUS;

@Schema(
    name = "ChangeStatusRequest",
    description = "Change todo status"
)
public record ChangeStatusRequest(

    @Schema(example = "DONE")
    TodoStatus status
) implements TodoUpdateRequest {

    @Override
    public TodoUpdateType type() {
        return CHANGE_STATUS;
    }
}