package com.sutulovai.challenges.todo.core.service.update;

import com.sutulovai.challenges.todo.core.service.base.LocalDateTimeProvider;
import com.sutulovai.challenges.todo.model.api.request.ChangeStatusRequest;
import com.sutulovai.challenges.todo.model.api.request.TodoUpdateRequest;
import com.sutulovai.challenges.todo.model.api.request.TodoUpdateType;
import com.sutulovai.challenges.todo.model.domain.TodoItem;
import com.sutulovai.challenges.todo.model.domain.TodoStatus;
import org.springframework.stereotype.Component;

import static com.sutulovai.challenges.todo.model.api.request.TodoUpdateType.CHANGE_STATUS;

@Component
public class ChangeStatusHandler implements UpdateTodoHandler {

    private final LocalDateTimeProvider localDateTimeProvider;

    public ChangeStatusHandler(LocalDateTimeProvider localDateTimeProvider) {
        this.localDateTimeProvider = localDateTimeProvider;
    }

    @Override
    public boolean supports(TodoUpdateType type) {
        return CHANGE_STATUS.equals(type);
    }

    @Override
    public TodoItem handle(TodoUpdateRequest request, TodoItem existing) {
        ChangeStatusRequest typed = (ChangeStatusRequest) request;

        if (typed.status() == TodoStatus.DONE) {
            return existing.markDone(localDateTimeProvider.now());
        }

        if (typed.status() == TodoStatus.NOT_DONE) {
            return existing.markNotDone();
        }

        throw new IllegalStateException("Unsupported status: " + typed.status());
    }
}