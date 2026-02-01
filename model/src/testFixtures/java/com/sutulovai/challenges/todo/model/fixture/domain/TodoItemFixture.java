package com.sutulovai.challenges.todo.model.fixture.domain;

import com.sutulovai.challenges.todo.model.domain.TodoItem;
import com.sutulovai.challenges.todo.model.domain.TodoStatus;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.sutulovai.challenges.todo.model.domain.TodoStatus.PAST_DUE;

public final class TodoItemFixture {

    private TodoItemFixture() {
    }

    public static TodoItem.Builder aTodoItem(LocalDateTime now) {
        return TodoItem.Builder.todoItem()
            .id(UUID.randomUUID())
            .description("some todo")
            .status(TodoStatus.NOT_DONE)
            .createdAt(now)
            .dueDate(null)
            .version(0);
    }

    public static TodoItem.Builder aTodoItemNotDone(LocalDateTime now) {
        return aTodoItem(now);
    }

    public static TodoItem.Builder aTodoItemDone(LocalDateTime now) {
        return aTodoItem(now)
            .status(TodoStatus.DONE)
            .doneAt(now.plusHours(1))
            .version(1);
    }

    public static TodoItem.Builder aTodoItemPastDue(LocalDateTime now) {
        return aTodoItem(now.minusDays(2))
            .dueDate(now.minusDays(1))
            .status(PAST_DUE);
    }
}