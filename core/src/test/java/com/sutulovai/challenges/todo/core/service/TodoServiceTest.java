package com.sutulovai.challenges.todo.core.service;

import com.sutulovai.challenges.todo.core.repository.TodoItemRepository;
import com.sutulovai.challenges.todo.core.service.base.LocalDateTimeProvider;
import com.sutulovai.challenges.todo.core.service.update.UpdateTodoHandler;
import com.sutulovai.challenges.todo.model.api.request.TodoUpdateRequest;
import com.sutulovai.challenges.todo.model.domain.TodoItem;
import com.sutulovai.challenges.todo.model.exception.NotFoundException;
import com.sutulovai.challenges.todo.model.exception.ValidationException;
import com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.sutulovai.challenges.todo.model.api.request.TodoUpdateType.CHANGE_DESCRIPTION;
import static com.sutulovai.challenges.todo.model.domain.TodoStatus.PAST_DUE;
import static com.sutulovai.challenges.todo.model.fixture.api.request.ChangeDescriptionRequestFixture.aChangeDescriptionRequest;
import static com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture.aTodoItemNotDone;
import static java.time.LocalDateTime.now;
import static java.util.UUID.randomUUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.internal.verification.VerificationModeFactory.times;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoItemRepository repository;

    @Mock
    private LocalDateTimeProvider timeProvider;

    @Mock
    private UpdateTodoHandler handler;

    private TodoService service;

    @BeforeEach
    void setUp() {
        service = new TodoService(List.of(handler), repository, timeProvider);
    }

    @Test
    void shouldCreateAndSaveTodoItem() {
        // given
        LocalDateTime now = now();
        when(repository.save(any(TodoItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // when
        TodoItem result = service.create("todo", null, now);

        // then
        assertThat(result.description).isEqualTo("todo");
        assertThat(result.createdAt).isEqualTo(now);
        verify(repository).save(result);
    }

    @Test
    void shouldReturnTodoItemById() {
        // given
        UUID id = randomUUID();
        LocalDateTime now = now();
        TodoItem item = aTodoItemNotDone(now).build();

        when(repository.findById(id)).thenReturn(Optional.of(item));

        // when
        TodoItem result = service.getById(id);

        // then
        assertThat(result).isEqualTo(item);
    }

    @Test
    void shouldFail_whenTodoItemNotFoundById() {
        // given
        UUID id = randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> service.getById(id))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("Todo item not found");
    }

    @Test
    void shouldFetchAllItems_whenIncludeDoneTrue() {
        // given
        LocalDateTime from = now().minusDays(2);
        LocalDateTime to = from.plusDays(2);
        TodoItem item = aTodoItemNotDone(from).build();

        when(repository.findEarliestCreatedAt()).thenReturn(Optional.of(from));
        when(timeProvider.now()).thenReturn(to);
        when(repository.findAllBetween(any(), any(), anyInt()))
            .thenReturn(List.of(item))
            .thenReturn(List.of());

        // when
        List<TodoItem> result = service.getAll(true);

        // then
        assertThat(result).containsExactly(item);
        verify(repository, atLeastOnce()).findAllBetween(any(), any(), anyInt());
        verify(repository, never()).findActiveBetween(any(), any(), anyInt());
    }

    @Test
    void shouldFetchOnlyActiveItems_whenIncludeDoneFalse() {
        // given
        LocalDateTime from = now().minusDays(1);
        LocalDateTime to = from.plusDays(1);
        TodoItem item = aTodoItemNotDone(from).build();

        when(repository.findEarliestCreatedAt()).thenReturn(Optional.of(from));
        when(timeProvider.now()).thenReturn(to);
        when(repository.findActiveBetween(any(), any(), anyInt()))
            .thenReturn(List.of(item))
            .thenReturn(List.of());

        // when
        List<TodoItem> result = service.getAll(false);

        // then
        assertThat(result).containsExactly(item);
        verify(repository, atLeastOnce()).findActiveBetween(any(), any(), anyInt());
        verify(repository, never()).findAllBetween(any(), any(), anyInt());
    }

    @Test
    void shouldUpdateTodoItemUsingMatchingHandler() {
        // given
        UUID id = randomUUID();
        LocalDateTime now = now();
        TodoItem existing = aTodoItemNotDone(now).build();
        TodoItem updated = existing.changeDescription("updated");

        TodoUpdateRequest request = aChangeDescriptionRequest().build();

        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(handler.supports(CHANGE_DESCRIPTION)).thenReturn(true);
        when(handler.handle(request, existing)).thenReturn(updated);
        when(repository.save(updated)).thenReturn(updated);

        // when
        TodoItem result = service.update(id, request);

        // then
        assertThat(result).isEqualTo(updated);
        verify(handler).handle(request, existing);
        verify(repository).save(updated);
    }

    @Test
    void shouldFail_whenNoHandlerSupportsType() {
        // given
        var id = randomUUID();
        var now = now();
        var existing = aTodoItemNotDone(now).build();

        var request = aChangeDescriptionRequest().build();

        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(handler.supports(any())).thenReturn(false);

        // when & then
        assertThatThrownBy(() -> service.update(id, request))
            .isInstanceOf(ValidationException.class)
            .hasMessage("Invalid update request, no handler found for type: CHANGE_DESCRIPTION");
    }

    @Test
    void shouldMarkOnlyOverdueItemsAsPastDue() {
        // given
        var now = now();
        var overdueDate = now.minusDays(1);
        var futureDate = now.plusHours(2);

        var overdue = TodoItemFixture.aTodoItemNotDone(overdueDate)
            .dueDate(overdueDate)
            .build();

        var future = TodoItemFixture.aTodoItemNotDone(futureDate)
            .dueDate(futureDate)
            .build();

        when(timeProvider.now()).thenReturn(now);

        when(repository.findEarliestNotDoneDueDate())
            .thenReturn(Optional.of(overdueDate));

        when(repository.findNotDoneWithDueDateBetween(any(), any(), anyInt()))
            .thenReturn(List.of(overdue, future))
            .thenReturn(List.of());

        // when
        service.markPastDue();

        // then
        verify(repository, times(1)).save(
            argThat(item -> item.id.equals(overdue.id) && item.status.equals(PAST_DUE))
        );

        verify(repository, never()).save(argThat(item -> item.id.equals(future.id)));
    }

    @Test
    void shouldNotSaveAnythingWhenNoItemsNeedUpdate() {
        // given
        var now = now();
        var future = TodoItemFixture.aTodoItemNotDone(now.plusDays(1))
            .dueDate(now.plusDays(1))
            .build();

        when(timeProvider.now()).thenReturn(now);
        when(repository.findEarliestNotDoneDueDate()).thenReturn(Optional.of(now.minusDays(1)));

        when(repository.findNotDoneWithDueDateBetween(any(), any(), anyInt()))
            .thenReturn(List.of(future))
            .thenReturn(List.of());

        // when
        service.markPastDue();

        // then
        verify(repository, never()).save(any());
    }

    @Test
    void shouldFallbackToDefaultWindowWhenNoDueDatesExist() {
        // given
        var now = now();
        when(timeProvider.now()).thenReturn(now);
        when(repository.findEarliestNotDoneDueDate()).thenReturn(Optional.empty());

        when(repository.findNotDoneWithDueDateBetween(any(), any(), anyInt()))
            .thenReturn(List.of());

        // when
        service.markPastDue();

        // then
        verify(repository).findNotDoneWithDueDateBetween(
            any(),
            eq(now),
            anyInt()
        );
    }
}