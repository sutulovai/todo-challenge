package com.sutulovai.challenges.todo.core.repository.jooq;

import com.sutulovai.challenges.todo.core.BaseFunctionalTest;
import com.sutulovai.challenges.todo.model.domain.TodoItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static com.sutulovai.challenges.todo.model.domain.TodoStatus.NOT_DONE;
import static com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture.aTodoItem;
import static com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture.aTodoItemDone;
import static com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture.aTodoItemNotDone;
import static java.time.LocalDateTime.now;
import static java.util.UUID.randomUUID;
import static org.assertj.core.api.Assertions.assertThat;

class JooqTodoItemRepositoryTest extends BaseFunctionalTest {

    @Autowired
    private JooqTodoItemRepository repository;

    @Test
    void shouldReturnEmptyWhenTableIsEmpty() {
        // when
        Optional<LocalDateTime> result = repository.findEarliestCreatedAt();

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnEarliestCreatedAt() {
        // given
        LocalDateTime now = LocalDateTime.now();

        TodoItem newer = aTodoItem(now.minusDays(1))
            .createdAt(now.minusDays(1))
            .build();

        TodoItem older = aTodoItem(now.minusDays(5))
            .createdAt(now.minusDays(5))
            .build();

        TodoItem middle = aTodoItem(now.minusDays(3))
            .createdAt(now.minusDays(3))
            .build();

        repository.save(newer);
        repository.save(older);
        repository.save(middle);

        // when
        Optional<LocalDateTime> result = repository.findEarliestCreatedAt();

        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(older.createdAt);
    }

    @Test
    void shouldReturnEarliestDueDate() {
        // given
        LocalDateTime now = LocalDateTime.now();

        TodoItem newer = aTodoItem(now.minusDays(1))
            .dueDate(now.minusDays(1))
            .build();

        TodoItem older = aTodoItem(now.minusDays(5))
            .dueDate(now.minusDays(5))
            .build();

        TodoItem done = aTodoItemDone(now.minusDays(5))
            .dueDate(now.minusDays(6))
            .build();

        TodoItem middle = aTodoItem(now.minusDays(3))
            .dueDate(now.minusDays(3))
            .build();

        repository.save(newer);
        repository.save(older);
        repository.save(done);
        repository.save(middle);

        // when
        Optional<LocalDateTime> result = repository.findEarliestNotDoneDueDate();

        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(older.dueDate);
    }

    @Test
    void shouldSaveAndFindTodoItemById() {
        // given
        LocalDateTime now = now();
        TodoItem item = aTodoItemNotDone(now).build();

        repository.save(item);

        // when
        Optional<TodoItem> result = repository.findById(item.id);

        // then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(item);
    }

    @Test
    void shouldReturnEmpty_WhenTodoItemDoesNotExist() {
        // when
        Optional<TodoItem> result = repository.findById(randomUUID());

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldUpdateExistingTodoItem() {
        // given
        LocalDateTime now = now();
        TodoItem original = aTodoItemNotDone(now).build();
        repository.save(original);

        TodoItem updated = original.changeDescription("updated description");

        // when
        repository.save(updated);

        // then
        TodoItem loaded = repository.findById(original.id).orElseThrow();
        assertThat(loaded).isEqualTo(updated);
        assertThat(loaded.version).isEqualTo(1);
    }

    @Test
    void shouldBeIdempotentWhenSavingSameEntityTwice() {
        // given
        LocalDateTime now = now();
        TodoItem item = aTodoItemNotDone(now).build();

        // when
        repository.save(item);
        repository.save(item);

        // then
        TodoItem loaded = repository.findById(item.id).orElseThrow();
        assertThat(loaded.version).isEqualTo(0);
    }

    @Test
    void shouldFindOnlyNotDoneItemsBetweenDatesOrderedAndLimited() {
        // given
        LocalDateTime now = now();

        TodoItem oldNotDone = aTodoItem(now.minusDays(3))
            .createdAt(now.minusDays(3))
            .build();

        TodoItem inRange1 = aTodoItem(now.minusDays(2))
            .createdAt(now.minusDays(2))
            .build();

        TodoItem inRange2 = aTodoItem(now.minusDays(1))
            .createdAt(now.minusDays(1))
            .build();

        TodoItem done = aTodoItemDone(now).build();

        repository.save(oldNotDone);
        repository.save(inRange1);
        repository.save(inRange2);
        repository.save(done);

        // when
        List<TodoItem> result = repository.findActiveBetween(
            now.minusDays(2).minusSeconds(1),
            now,
            10
        );

        // then
        assertThat(result)
            .extracting(it -> it.id)
            .containsExactly(
                inRange1.id,
                inRange2.id
            );

        assertThat(result).allMatch(it -> it.status == NOT_DONE);
    }

    @Test
    void shouldFindOnlyDoneItemsBetweenDueDateOrderedAndLimited() {
        // given
        LocalDateTime now = now();

        TodoItem old = aTodoItem(now.minusDays(3))
            .dueDate(now.minusDays(3))
            .build();

        TodoItem inRange1 = aTodoItem(now.minusDays(2))
            .dueDate(now.minusDays(2))
            .build();

        TodoItem inRange2 = aTodoItem(now.minusDays(1))
            .dueDate(now.minusDays(1))
            .build();

        TodoItem done = aTodoItemDone(now).build();

        repository.save(old);
        repository.save(inRange1);
        repository.save(inRange2);
        repository.save(done);

        // when
        List<TodoItem> result = repository.findNotDoneWithDueDateBetween(
            now.minusDays(2).minusSeconds(1),
            now,
            10
        );

        // then
        assertThat(result)
            .extracting(it -> it.id)
            .containsExactly(
                inRange1.id,
                inRange2.id
            );

        assertThat(result).allMatch(it -> it.status == NOT_DONE);
    }

    @Test
    void shouldReturnEmpty_WhenNoItemsInRange() {
        // given
        LocalDateTime now = now();
        repository.save(aTodoItem(now.minusDays(10)).build());

        // when
        List<TodoItem> result = repository.findActiveBetween(
            now.minusDays(1),
            now,
            10
        );

        // then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindActiveBetweenShouldRespectMaxLimit() {
        // given
        LocalDateTime now = now();

        for (int i = 0; i < 250; i++) {
            TodoItem item = aTodoItem(now.minusMinutes(i))
                .createdAt(now.minusMinutes(i))
                .build();
            repository.save(item);
        }

        // when
        List<TodoItem> result = repository.findActiveBetween(
            now.minusDays(1),
            now.plusSeconds(1),
            500
        );

        // then
        assertThat(result).hasSize(200);
    }
}