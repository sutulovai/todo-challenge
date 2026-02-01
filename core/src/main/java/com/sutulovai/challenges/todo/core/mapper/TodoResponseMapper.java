package com.sutulovai.challenges.todo.core.mapper;

import com.sutulovai.challenges.todo.model.api.response.TodoResponse;
import com.sutulovai.challenges.todo.model.domain.TodoItem;

public final class TodoResponseMapper {

    private TodoResponseMapper() {
    }

    public static TodoResponse mapToTodoResponse(TodoItem todoItem) {
        return new TodoResponse(
            todoItem.id,
            todoItem.description,
            todoItem.status,
            todoItem.createdAt,
            todoItem.dueDate,
            todoItem.doneAt,
            todoItem.version
        );
    }
}
