package com.sutulovai.challenges.todo.core.mapper;

import com.sutulovai.challenges.todo.model.api.response.TodoResponse;
import com.sutulovai.challenges.todo.model.domain.TodoItem;
import com.sutulovai.challenges.todo.model.domain.TodoStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TodoResponseMapperTest {

    @Test
    void shouldMapTodoItemToResponse() {
        // given
        LocalDateTime now = LocalDateTime.now();

        TodoItem todoItem = TodoItem.create(
            "Buy milk",
            now.plusDays(1),
            now
        );

        TodoItem doneTodo = todoItem.markDone(now.plusHours(1));

        // when
        TodoResponse response = TodoResponseMapper.mapToTodoResponse(doneTodo);

        // then
        assertThat(response.id()).isEqualTo(doneTodo.id);
        assertThat(response.description()).isEqualTo(doneTodo.description);
        assertThat(response.status()).isEqualTo(doneTodo.status);
        assertThat(response.createdAt()).isEqualTo(doneTodo.createdAt);
        assertThat(response.dueDate()).isEqualTo(doneTodo.dueDate);
        assertThat(response.doneAt()).isEqualTo(doneTodo.doneAt);
        assertThat(response.version()).isEqualTo(doneTodo.version);
    }

    @Test
    void shouldMapTodoItemWithNullOptionalFields() {
        // given
        LocalDateTime now = LocalDateTime.now();

        TodoItem todoItem = TodoItem.create(
            "Write tests",
            null,
            now
        );

        // when
        TodoResponse response = TodoResponseMapper.mapToTodoResponse(todoItem);

        // then
        assertThat(response.description()).isEqualTo("Write tests");
        assertThat(response.status()).isEqualTo(TodoStatus.NOT_DONE);
        assertThat(response.createdAt()).isEqualTo(now);
        assertThat(response.dueDate()).isNull();
        assertThat(response.doneAt()).isNull();
        assertThat(response.version()).isEqualTo(todoItem.version);
    }
}