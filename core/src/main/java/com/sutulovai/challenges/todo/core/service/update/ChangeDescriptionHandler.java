package com.sutulovai.challenges.todo.core.service.update;

import com.sutulovai.challenges.todo.model.api.request.ChangeDescriptionRequest;
import com.sutulovai.challenges.todo.model.api.request.TodoUpdateRequest;
import com.sutulovai.challenges.todo.model.api.request.TodoUpdateType;
import com.sutulovai.challenges.todo.model.domain.TodoItem;
import org.springframework.stereotype.Component;

import static com.sutulovai.challenges.todo.model.api.request.TodoUpdateType.CHANGE_DESCRIPTION;

@Component
public class ChangeDescriptionHandler implements UpdateTodoHandler {

    @Override
    public boolean supports(TodoUpdateType type) {
        return CHANGE_DESCRIPTION.equals(type);
    }

    @Override
    public TodoItem handle(TodoUpdateRequest request, TodoItem existing) {
        ChangeDescriptionRequest typed = (ChangeDescriptionRequest) request;

        return existing.changeDescription(typed.description());
    }
}