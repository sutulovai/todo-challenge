package com.sutulovai.challenges.todo.model.api.request;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;

import static com.fasterxml.jackson.annotation.JsonTypeInfo.As.PROPERTY;
import static com.fasterxml.jackson.annotation.JsonTypeInfo.Id.NAME;

@Schema(
    title = "Todo update request",
    description = "Base request for updating todo item",
    oneOf = {
        ChangeDescriptionRequest.class,
        ChangeStatusRequest.class
    },
    discriminatorProperty = "type",
    discriminatorMapping = {
        @DiscriminatorMapping(
            value = "CHANGE_DESCRIPTION",
            schema = ChangeDescriptionRequest.class
        ),
        @DiscriminatorMapping(
            value = "CHANGE_STATUS",
            schema = ChangeStatusRequest.class
        )
    }
)
@JsonTypeInfo(
    use = NAME,
    include = PROPERTY,
    property = "type",
    visible = true
)
@JsonSubTypes({
    @Type(value = ChangeDescriptionRequest.class, name = "CHANGE_DESCRIPTION"),
    @Type(value = ChangeStatusRequest.class, name = "CHANGE_STATUS")
})
public sealed interface TodoUpdateRequest
    permits ChangeDescriptionRequest, ChangeStatusRequest {

    TodoUpdateType type();
}