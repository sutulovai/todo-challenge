package com.sutulovai.challenges.todo.model.fixture.api.response;

import com.sutulovai.challenges.todo.model.api.response.TodoResponse;
import com.sutulovai.challenges.todo.model.domain.TodoStatus;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.sutulovai.challenges.todo.model.domain.TodoStatus.NOT_DONE;
import static java.util.UUID.randomUUID;

public final class TodoResponseFixture {

    private TodoResponseFixture() {
    }

    public static Builder aTodoResponse() {
        return new Builder()
            .id(randomUUID())
            .description("some todo")
            .status(NOT_DONE)
            .createdAt(LocalDateTime.now())
            .dueDate(null)
            .doneAt(null);
    }

    public static final class Builder {

        private UUID id;
        private String description;
        private TodoStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime dueDate;
        private LocalDateTime doneAt;
        private Integer version;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder status(TodoStatus status) {
            this.status = status;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder dueDate(LocalDateTime dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public Builder doneAt(LocalDateTime doneAt) {
            this.doneAt = doneAt;
            return this;
        }

        public Builder version(Integer version) {
            this.version = version;
            return this;
        }

        public TodoResponse build() {
            return new TodoResponse(
                id,
                description,
                status,
                createdAt,
                dueDate,
                doneAt,
                version
            );
        }
    }
}
