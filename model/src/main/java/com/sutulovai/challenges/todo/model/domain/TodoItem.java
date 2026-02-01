package com.sutulovai.challenges.todo.model.domain;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

import static com.sutulovai.challenges.todo.model.domain.DomainPreconditions.require;
import static com.sutulovai.challenges.todo.model.domain.TodoStatus.PAST_DUE;

public final class TodoItem {

    public final UUID id;
    public final String description;
    public final TodoStatus status;
    public final LocalDateTime createdAt;
    public final LocalDateTime dueDate;
    public final LocalDateTime doneAt;
    public final long version;

    private TodoItem(Builder builder) {
        this.id = builder.id;
        this.description = builder.description;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.dueDate = builder.dueDate;
        this.doneAt = builder.doneAt;
        this.version = builder.version;
    }

    public static TodoItem create(
        String description,
        LocalDateTime dueDate,
        LocalDateTime now
    ) {
        require(now != null, "Now is required");

        return Builder.todoItem()
            .id(UUID.randomUUID())
            .description(description)
            .status(TodoStatus.NOT_DONE)
            .createdAt(now)
            .dueDate(dueDate)
            .version(0)
            .build();
    }

    public TodoItem changeDescription(String newDescription) {
        forbidIfPastDue();
        require(newDescription != null && !newDescription.isBlank(), "description must be provided");

        return Builder.todoItem()
            .from(this)
            .description(newDescription)
            .nextVersion()
            .build();
    }

    public TodoItem markDone(LocalDateTime at) {
        forbidIfPastDue();
        require(status != TodoStatus.DONE, "Todo is already DONE");
        require(at != null, "doneAt must be provided");

        return Builder.todoItem()
            .from(this)
            .status(TodoStatus.DONE)
            .doneAt(at)
            .nextVersion()
            .build();
    }

    public TodoItem markNotDone() {
        forbidIfPastDue();
        require(status == TodoStatus.DONE, "Only DONE todo can be marked as NOT_DONE");

        return Builder.todoItem()
            .from(this)
            .status(TodoStatus.NOT_DONE)
            .doneAt(null)
            .nextVersion()
            .build();
    }

    public TodoItem markPastDueIfNeeded(LocalDateTime now) {
        require(now != null, "Now is required");

        if (status != TodoStatus.DONE &&
            dueDate != null &&
            dueDate.isBefore(now)
        ) {
            return Builder.todoItem()
                .from(this)
                .status(PAST_DUE)
                .nextVersion()
                .build();
        }

        return this;
    }

    private void forbidIfPastDue() {
        require(status != PAST_DUE, "Past due todo cannot be modified");
    }

    public static final class Builder {

        private UUID id;
        private String description;
        private TodoStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime dueDate;
        private LocalDateTime doneAt;
        private long version;

        private Builder() {}

        public static Builder todoItem() {
            return new Builder();
        }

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

        public Builder version(long version) {
            this.version = version;
            return this;
        }

        public Builder nextVersion() {
            this.version = this.version + 1;
            return this;
        }

        public Builder from(TodoItem item) {
            this.id = item.id;
            this.description = item.description;
            this.status = item.status;
            this.createdAt = item.createdAt;
            this.dueDate = item.dueDate;
            this.doneAt = item.doneAt;
            this.version = item.version;
            return this;
        }

        public TodoItem build() {
            validate();
            return new TodoItem(this);
        }

        private void validate() {
            require(id != null, "id is required");
            require(description != null && !description.isBlank(), "description is required");
            require(status != null, "status is required");
            require(createdAt != null, "createdAt is required");

            if (status == TodoStatus.DONE) {
                require(doneAt != null, "doneAt must be set when status is DONE");
            }

            if (doneAt != null) {
                require(status == TodoStatus.DONE, "doneAt is allowed only when status is DONE");
            }

            require(version >= 0, "version must be non-negative");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TodoItem todoItem = (TodoItem) o;
        return version == todoItem.version
            && Objects.equals(id, todoItem.id)
            && Objects.equals(description, todoItem.description)
            && status == todoItem.status
            && Objects.equals(createdAt, todoItem.createdAt)
            && Objects.equals(dueDate, todoItem.dueDate)
            && Objects.equals(doneAt, todoItem.doneAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, description, status, createdAt, dueDate, doneAt, version);
    }
}