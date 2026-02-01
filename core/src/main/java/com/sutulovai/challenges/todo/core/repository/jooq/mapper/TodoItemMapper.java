package com.sutulovai.challenges.todo.core.repository.jooq.mapper;

import com.sutulovai.challenges.todo.model.domain.TodoItem;
import com.sutulovai.challenges.todo.model.domain.TodoStatus;
import com.sutulovai.challenges.todo.jooq.tables.records.TodoItemRecord;

public class TodoItemMapper {

    private TodoItemMapper() {
    }

    public static TodoItem toDomain(TodoItemRecord record) {
        return TodoItem.Builder.todoItem()
            .id(record.getId())
            .description(record.getDescription())
            .status(TodoStatus.valueOf(record.getStatus()))
            .createdAt(record.getCreatedAt())
            .dueDate(record.getDueDate())
            .doneAt(record.getDoneAt())
            .version(record.getVersion())
            .build();
    }

    public static void toRecord(TodoItem item, TodoItemRecord record) {
        record.setId(item.id);
        record.setDescription(item.description);
        record.setStatus(item.status.name());
        record.setCreatedAt(item.createdAt);
        record.setDueDate(item.dueDate);
        record.setDoneAt(item.doneAt);
        record.setVersion(item.version);
    }
}