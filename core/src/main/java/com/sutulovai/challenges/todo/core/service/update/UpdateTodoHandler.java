package com.sutulovai.challenges.todo.core.service.update;

import com.sutulovai.challenges.todo.model.api.request.TodoUpdateRequest;
import com.sutulovai.challenges.todo.model.api.request.TodoUpdateType;
import com.sutulovai.challenges.todo.model.domain.TodoItem;

public interface UpdateTodoHandler {

    boolean supports(TodoUpdateType type);

    TodoItem handle(TodoUpdateRequest request, TodoItem existing);
}