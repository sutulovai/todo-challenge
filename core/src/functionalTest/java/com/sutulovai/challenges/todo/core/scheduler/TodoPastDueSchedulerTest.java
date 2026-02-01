package com.sutulovai.challenges.todo.core.scheduler;

import com.sutulovai.challenges.todo.core.BaseFunctionalTest;
import com.sutulovai.challenges.todo.core.repository.TodoItemRepository;
import com.sutulovai.challenges.todo.core.service.TodoService;
import com.sutulovai.challenges.todo.core.service.base.LocalDateTimeProvider;
import com.sutulovai.challenges.todo.model.domain.TodoItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

import static com.sutulovai.challenges.todo.model.domain.TodoStatus.DONE;
import static com.sutulovai.challenges.todo.model.domain.TodoStatus.NOT_DONE;
import static com.sutulovai.challenges.todo.model.domain.TodoStatus.PAST_DUE;
import static com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture.aTodoItem;
import static com.sutulovai.challenges.todo.model.fixture.domain.TodoItemFixture.aTodoItemDone;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class TodoPastDueSchedulerTest extends BaseFunctionalTest {

    @Autowired
    private TodoService todoService;

    @Autowired
    private TodoItemRepository repository;

    @Autowired
    private LocalDateTimeProvider timeProvider;

    @Test
    void shouldMarkOnlyPastDueNotDoneItems() {
        // given
        LocalDateTime now = timeProvider.now();

        TodoItem pastDue = aTodoItem(now.minusDays(2))
            .dueDate(now.minusDays(1))
            .build();

        TodoItem futureDue = aTodoItem(now.minusDays(2))
            .dueDate(now.plusDays(1))
            .build();

        TodoItem donePastDue = aTodoItemDone(now.minusDays(2))
            .dueDate(now.minusDays(1))
            .build();

        repository.save(pastDue);
        repository.save(futureDue);
        repository.save(donePastDue);

        // when
        todoService.markPastDue();

        // then
        TodoItem updatedPastDue = repository.findById(pastDue.id).orElseThrow();
        TodoItem unchangedFuture = repository.findById(futureDue.id).orElseThrow();
        TodoItem unchangedDone = repository.findById(donePastDue.id).orElseThrow();

        assertThat(updatedPastDue.status).isEqualTo(PAST_DUE);
        assertThat(unchangedFuture.status).isEqualTo(NOT_DONE);
        assertThat(unchangedDone.status).isEqualTo(DONE);
    }
}
