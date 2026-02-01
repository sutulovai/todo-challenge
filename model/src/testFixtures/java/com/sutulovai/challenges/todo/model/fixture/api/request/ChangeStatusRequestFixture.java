package com.sutulovai.challenges.todo.model.fixture.api.request;

import com.sutulovai.challenges.todo.model.api.request.ChangeStatusRequest;
import com.sutulovai.challenges.todo.model.domain.TodoStatus;

public final class ChangeStatusRequestFixture {

    private ChangeStatusRequestFixture() {
    }

    public static Builder aChangeStatusRequest() {
        return new Builder()
            .status(TodoStatus.DONE);
    }

    public static final class Builder {

        private TodoStatus status;

        public Builder status(TodoStatus status) {
            this.status = status;
            return this;
        }

        public ChangeStatusRequest build() {
            return new ChangeStatusRequest(status);
        }
    }
}