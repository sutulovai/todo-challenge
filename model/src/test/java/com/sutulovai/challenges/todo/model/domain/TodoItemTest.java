package com.sutulovai.challenges.todo.model.domain;

import com.sutulovai.challenges.todo.model.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture.aTodoItem;
import static com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture.aTodoItemDone;
import static com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture.aTodoItemNotDone;
import static com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture.aTodoItemPastDue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TodoItemTest {

    private static final LocalDateTime NOW = LocalDateTime.now();

    @Test
    void shouldCreateTodoWithInitialVersion_whenBuiltFromFixture() {
        // given
        TodoItem todo = aTodoItemNotDone(NOW).build();

        // then
        assertEquals(0, todo.version);
        assertEquals(TodoStatus.NOT_DONE, todo.status);
        assertEquals(NOW, todo.createdAt);
    }

    @Test
    void shouldIncrementVersion_whenDescriptionChanged() {
        // given
        TodoItem todo = aTodoItemNotDone(NOW).build();

        // when
        TodoItem updated = todo.changeDescription("updated");

        // then
        assertEquals(1, updated.version);
        assertEquals("updated", updated.description);
    }

    @Test
    void shouldMarkTodoAsDoneAndIncrementVersion_whenMarkedDone() {
        // given
        TodoItem todo = aTodoItemNotDone(NOW).build();
        LocalDateTime doneAt = NOW.plusHours(2);

        // when
        TodoItem done = todo.markDone(doneAt);

        // then
        assertEquals(TodoStatus.DONE, done.status);
        assertEquals(doneAt, done.doneAt);
        assertEquals(1, done.version);
    }

    @Test
    void shouldReopenTodoAndIncrementVersion_whenMarkedNotDone() {
        // given
        TodoItem done = aTodoItemDone(NOW).build();

        // when
        TodoItem reopened = done.markNotDone();

        // then
        assertEquals(TodoStatus.NOT_DONE, reopened.status);
        assertNull(reopened.doneAt);
        assertEquals(2, reopened.version);
    }

    @Test
    void shouldMarkTodoAsPastDueAndIncrementVersion_whenDueDateIsInPast() {
        // given
        TodoItem todo = aTodoItem(NOW)
            .dueDate(NOW.minusDays(1))
            .build();

        // when
        TodoItem pastDue = todo.markPastDueIfNeeded(NOW);

        // then
        assertEquals(TodoStatus.PAST_DUE, pastDue.status);
        assertEquals(1, pastDue.version);
    }

    @Test
    void shouldNotModifyTodo_whenMarkPastDueIsNotApplicable() {
        // given
        TodoItem todo = aTodoItemNotDone(NOW).build();

        // when
        TodoItem unchanged = todo.markPastDueIfNeeded(NOW.minusHours(1));

        // then
        assertSame(todo, unchanged);
        assertEquals(0, unchanged.version);
    }

    @Test
    void shouldForbidAnyModification_whenTodoIsPastDue() {
        // given
        TodoItem pastDue = aTodoItemPastDue(NOW).build();

        // when & then
        assertThrows(ValidationException.class, () -> pastDue.changeDescription("nope"));
    }
}
