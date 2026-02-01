package com.sutulovai.challenges.todo.core.input;

import com.sutulovai.challenges.todo.core.mapper.TodoResponseMapper;
import com.sutulovai.challenges.todo.core.service.TodoService;
import com.sutulovai.challenges.todo.core.service.base.LocalDateTimeProvider;
import com.sutulovai.challenges.todo.model.api.request.CreateTodoRequest;
import com.sutulovai.challenges.todo.model.api.request.TodoUpdateRequest;
import com.sutulovai.challenges.todo.model.api.response.TodoResponse;
import com.sutulovai.challenges.todo.model.domain.TodoItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

import static com.sutulovai.challenges.todo.core.mapper.TodoResponseMapper.mapToTodoResponse;
import static java.util.stream.Collectors.toList;

@RestController
@RequestMapping("/api/todos")
@Tag(name = "Todo API")
public class TodoController {

    private final TodoService service;
    private final LocalDateTimeProvider localDateTimeProvider;

    public TodoController(TodoService service, LocalDateTimeProvider localDateTimeProvider) {
        this.service = service;
        this.localDateTimeProvider = localDateTimeProvider;
    }

    @PostMapping
    @Operation(summary = "Create a new todo item")
    public TodoResponse create(@RequestBody @Valid CreateTodoRequest request) {
        TodoItem item = service.create(
            request.description(),
            request.dueDate(),
            localDateTimeProvider.now()
        );

        return mapToTodoResponse(item);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get todo item details")
    public TodoResponse getById(@PathVariable UUID id) {
        return mapToTodoResponse(service.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all todo items")
    public List<TodoResponse> getAll(
        @RequestParam(defaultValue = "false") boolean includeDone
    ) {
        return service.getAll(includeDone)
            .stream()
            .map(TodoResponseMapper::mapToTodoResponse)
            .collect(toList());
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update todo item")
    public TodoResponse update(
        @PathVariable UUID id,
        @RequestBody @Valid TodoUpdateRequest request
    ) {
        TodoItem updated = service.update(id, request);
        return mapToTodoResponse(updated);
    }
}