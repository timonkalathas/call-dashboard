package com.aircall.dashboard.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class CallControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void shouldReturnActiveCalls() throws Exception {
        mockMvc.perform(get("/calls"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calls", hasSize(8)))
                .andExpect(jsonPath("$.calls[*].id", not(hasItem("3"))));
    }

    @Test
    void shouldReturnCallWithNotes() throws Exception {
        mockMvc.perform(get("/calls/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.notes[0].content", containsString("Technical support resolved")));
    }

    @Test
    void shouldReturnEmptyNotesArrayWhenCallHasNoNotes() throws Exception {
        mockMvc.perform(get("/calls/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.notes").isArray())
                .andExpect(jsonPath("$.notes", hasSize(0)));
    }

    @Test
    void shouldReturn404WhenCallNotFound() throws Exception {
        mockMvc.perform(get("/calls/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Call not found"));
    }

    @Test
    void shouldReturn404WhenRouteDoesNotExist() throws Exception {
        mockMvc.perform(get("/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void shouldArchiveCallAndExcludeFromActiveList() throws Exception {
        mockMvc.perform(patch("/calls/1/archive"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.is_archived").value(true));

        mockMvc.perform(get("/calls"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calls[*].id", not(hasItem("1"))));
    }

    @Test
    void shouldReturn404WhenArchivingUnknownCall() throws Exception {
        mockMvc.perform(patch("/calls/999/archive"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Call not found"));
    }

    @Test
    void shouldAddNoteToCallAndPersistIt() throws Exception {
        mockMvc.perform(post("/calls/1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Follow up next week\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.content").value("Follow up next week"));

        mockMvc.perform(get("/calls/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notes[*].content", hasItem("Follow up next week")));
    }

    @Test
    void shouldReturn400WhenNoteContentIsBlankOrMissing() throws Exception {
        mockMvc.perform(post("/calls/1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Content is required"));

        mockMvc.perform(post("/calls/1/notes"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Content is required"));
    }

    @Test
    void shouldReturn404WhenAddingNoteToUnknownCall() throws Exception {
        mockMvc.perform(post("/calls/999/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Follow up\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Call not found"));
    }
}
