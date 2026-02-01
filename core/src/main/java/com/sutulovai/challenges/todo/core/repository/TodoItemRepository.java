package com.sutulovai.challenges.todo.core.repository;

import com.sutulovai.challenges.todo.model.domain.TodoItem;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TodoItemRepository {

    Optional<LocalDateTime> findEarliestCreatedAt();

    Optional<LocalDateTime> findEarliestNotDoneDueDate();

    Optional<TodoItem> findById(UUID id);

    List<TodoItem> findAllBetween(
        LocalDateTime from,
        LocalDateTime to,
        int limit
    );

    List<TodoItem> findActiveBetween(
        LocalDateTime from,
        LocalDateTime to,
        int limit
    );

    List<TodoItem> findNotDoneWithDueDateBetween(
        LocalDateTime from,
        LocalDateTime to,
        int limit);

    TodoItem save(TodoItem item);
}