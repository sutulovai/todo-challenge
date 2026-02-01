package com.sutulovai.challenges.todo.core.service;

import com.sutulovai.challenges.todo.core.repository.TodoItemRepository;
import com.sutulovai.challenges.todo.core.service.base.DateWindowFetcher;
import com.sutulovai.challenges.todo.core.service.base.DateWindowFetcher.FetchFunction;
import com.sutulovai.challenges.todo.core.service.base.LocalDateTimeProvider;
import com.sutulovai.challenges.todo.core.service.update.UpdateTodoHandler;
import com.sutulovai.challenges.todo.model.api.request.TodoUpdateRequest;
import com.sutulovai.challenges.todo.model.domain.TodoItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static com.sutulovai.challenges.todo.core.service.base.DateWindowFetcher.DEFAULT_LIMIT;
import static com.sutulovai.challenges.todo.core.service.base.DateWindowFetcher.DEFAULT_WINDOW_DURATION;
import static com.sutulovai.challenges.todo.model.exception.NotFoundException.notFound;
import static com.sutulovai.challenges.todo.model.exception.ValidationException.invalidUpdate;

@Service
public class TodoService {

    private final List<UpdateTodoHandler> handlers;
    private final TodoItemRepository repository;
    private final LocalDateTimeProvider localDateTimeProvider;

    public TodoService(
        List<UpdateTodoHandler> handlers,
        TodoItemRepository repository, LocalDateTimeProvider localDateTimeProvider
    ) {
        this.handlers = handlers;
        this.repository = repository;
        this.localDateTimeProvider = localDateTimeProvider;
    }

    public TodoItem create(
        String description,
        LocalDateTime dueDate,
        LocalDateTime now
    ) {
        var item = TodoItem.create(
            description,
            dueDate,
            now
        );

        return repository.save(item);
    }

    public TodoItem getById(UUID id) {
        return repository
            .findById(id)
            .orElseThrow(() -> notFound(id));
    }

    public List<TodoItem> getAll(boolean includeDone) {
        var from = repository.findEarliestCreatedAt().orElse(localDateTimeProvider.now());
        var to = localDateTimeProvider.now();
        var fetchFunction = includeDone ? fetchAll() : fetchActive();

        var fetcher = new DateWindowFetcher<>(
            from,
            to,
            DEFAULT_WINDOW_DURATION,
            DEFAULT_LIMIT,
            fetchFunction,
            item -> item.createdAt
        );

        return fetcher
            .streamBatches()
            .flatMap(List::stream)
            .toList();
    }

    public TodoItem update(UUID id, TodoUpdateRequest request) {
        var existing = getById(id);

        var updated = handlers.stream()
            .filter(h -> h.supports(request.type()))
            .findFirst()
            .orElseThrow(() -> invalidUpdate("Invalid update request, no handler found for type: " + request.type()))
            .handle(request, existing);

        return repository.save(updated);
    }

    @Transactional
    public void markPastDue() {
        LocalDateTime now = localDateTimeProvider.now();
        var earliestDueDate = repository.findEarliestNotDoneDueDate().orElse(localDateTimeProvider.now().minus(DEFAULT_WINDOW_DURATION));

        DateWindowFetcher<TodoItem> fetcher = new DateWindowFetcher<>(
            earliestDueDate,
            now,
            DEFAULT_WINDOW_DURATION,
            DEFAULT_LIMIT,
            repository::findNotDoneWithDueDateBetween,
            item -> item.dueDate
        );

        fetcher.streamBatches()
            .forEach(batch -> {
                batch.forEach(item -> {
                    TodoItem updated = item.markPastDueIfNeeded(now);

                    if (updated != item) {
                        repository.save(updated);
                    }
                });
            });
    }

    private FetchFunction<TodoItem> fetchAll() {
        return repository::findAllBetween;
    }

    private FetchFunction<TodoItem> fetchActive() {
        return repository::findActiveBetween;
    }
}