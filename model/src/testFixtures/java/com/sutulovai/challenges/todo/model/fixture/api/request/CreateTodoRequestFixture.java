package com.sutulovai.challenges.todo.model.fixture.api.request;

import com.sutulovai.challenges.todo.model.api.request.CreateTodoRequest;

import java.time.LocalDateTime;

public final class CreateTodoRequestFixture {

    private CreateTodoRequestFixture() {
    }

    public static Builder aCreateTodoRequest() {
        return new Builder()
            .description("some todo")
            .dueDate(null);
    }

    public static final class Builder {

        private String description;
        private LocalDateTime dueDate;

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder dueDate(LocalDateTime dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public CreateTodoRequest build() {
            return new CreateTodoRequest(description, dueDate);
        }
    }
}