package com.sutulovai.challenges.todo.model.fixture.api.request;

import com.sutulovai.challenges.todo.model.api.request.ChangeDescriptionRequest;

public final class ChangeDescriptionRequestFixture {

    private ChangeDescriptionRequestFixture() {
    }

    public static Builder aChangeDescriptionRequest() {
        return new Builder()
            .description("updated description");
    }

    public static final class Builder {

        private String description;

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public ChangeDescriptionRequest build() {
            return new ChangeDescriptionRequest(description);
        }
    }
}