package com.sutulovai.challenges.todo.core.scheduler;

import com.sutulovai.challenges.todo.core.service.TodoService;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TodoPastDueScheduler {

    private final TodoService todoService;

    public TodoPastDueScheduler(TodoService todoService) {
        this.todoService = todoService;
    }

    @Scheduled(cron = "0 */1 * * * *")
    @SchedulerLock(
        name = "todo_mark_past_due",
        lockAtMostFor = "PT5M",
        lockAtLeastFor = "PT30S"
    )
    public void markPastDue() {
        todoService.markPastDue();
    }
}