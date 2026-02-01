package com.sutulovai.challenges.todo.core.input;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sutulovai.challenges.todo.core.BaseFunctionalTest;
import com.sutulovai.challenges.todo.model.api.request.CreateTodoRequest;
import com.sutulovai.challenges.todo.model.fixture.api.request.CreateTodoRequestFixture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static com.sutulovai.challenges.todo.model.domain.TodoStatus.DONE;
import static com.sutulovai.challenges.todo.model.fixture.api.request.ChangeDescriptionRequestFixture.aChangeDescriptionRequest;
import static com.sutulovai.challenges.todo.model.fixture.api.request.ChangeStatusRequestFixture.aChangeStatusRequest;
import static java.util.UUID.randomUUID;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TodoControllerTest extends BaseFunctionalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateTodo() throws Exception {
        // given
        var request = CreateTodoRequestFixture.aCreateTodoRequest().build();

        // when & then
        mockMvc.perform(post("/api/todos")
                            .contentType(APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").isNotEmpty())
            .andExpect(jsonPath("$.description").value(request.description()))
            .andExpect(jsonPath("$.status").value("NOT_DONE"))
            .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void shouldReturn400_whenCreateTodoInvalid() throws Exception {
        // given
        var invalidRequest = new CreateTodoRequest("", null);

        // when & then
        mockMvc.perform(post("/api/todos")
                            .contentType(APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetTodoById() throws Exception {
        // given
        UUID id = createTodoAndReturnId();

        // when & then
        mockMvc.perform(get("/api/todos/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void shouldReturn404_whenTodoNotFound() throws Exception {
        // when & then
        mockMvc.perform(get("/api/todos/{id}", randomUUID())).andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateTodoDescription() throws Exception {
        // given
        UUID id = createTodoAndReturnId();
        var request = aChangeDescriptionRequest().build();

        // when & then
        mockMvc.perform(patch("/api/todos/{id}", id)
                            .contentType(APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.description").value(request.description()));
    }

    @Test
    void shouldUpdateTodoStatus() throws Exception {
        // given
        UUID id = createTodoAndReturnId();
        var request = aChangeStatusRequest().status(DONE).build();

        // when & then
        mockMvc.perform(patch("/api/todos/{id}", id)
                            .contentType(APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value(request.status().name()));
    }

    @Test
    void updateTodoStatusShouldThrow_whenUpdatingWithSameStatus() throws Exception {
        // given
        UUID id = createTodoAndReturnId();
        var request = aChangeStatusRequest().status(DONE).build();
        mockMvc.perform(patch("/api/todos/{id}", id)
                            .contentType(APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)));

        // when & then
        mockMvc.perform(patch("/api/todos/{id}", id)
                            .contentType(APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400_whenUpdateHasUnknownType() throws Exception {
        // given
        UUID id = createTodoAndReturnId();

        String invalidJson = """
            {
              "type": "UNKNOWN_TYPE",
              "description": "whatever"
            }
            """;

        // when & then
        mockMvc.perform(patch("/api/todos/{id}", id)
                            .contentType(APPLICATION_JSON)
                            .content(invalidJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400_whenUpdateBodyInvalid() throws Exception {
        // given
        String invalidJson = """
            {
              "type": "CHANGE_DESCRIPTION",
              "description": ""
            }
            """;

        // when & then
        mockMvc.perform(patch("/api/todos/{id}", randomUUID())
                            .contentType(APPLICATION_JSON)
                            .content(invalidJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetAllTodos() throws Exception {
        // given
        createTodoAndReturnId();

        // when & then
        mockMvc.perform(get("/api/todos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].id").exists());
    }

    @Test
    void shouldGetAllTodosIncludingDone() throws Exception {
        // given
        var created = createTodoAndReturnId();
        var done = createTodoAndReturnId();
        mockMvc.perform(patch("/api/todos/{id}", done)
                            .contentType(APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(aChangeStatusRequest().status(DONE).build())));

        // when & then
        mockMvc.perform(get("/api/todos").param("includeDone", "true"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].id").value(created.toString()))
            .andExpect(jsonPath("$[1].id").value(done.toString()));
    }

    private UUID createTodoAndReturnId() throws Exception {
        var request = CreateTodoRequestFixture.aCreateTodoRequest().build();

        var response = mockMvc.perform(
                post("/api/todos")
                    .contentType(APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
            .andReturn()
            .getResponse()
            .getContentAsString();

        return UUID.fromString(
            objectMapper.readTree(response).get("id").asText()
        );
    }
}