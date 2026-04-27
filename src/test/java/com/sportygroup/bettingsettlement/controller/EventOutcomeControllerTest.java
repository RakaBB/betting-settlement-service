package com.sportygroup.bettingsettlement.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportygroup.bettingsettlement.dto.EventOutcomeRequest;
import com.sportygroup.bettingsettlement.service.EventOutcomeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventOutcomeController.class)
class EventOutcomeControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private EventOutcomeService eventOutcomeService;

    @Test
    void returns202ForValidRequest() throws Exception {
        EventOutcomeRequest request =
            new EventOutcomeRequest("event-100", "Arsenal vs Chelsea", "team-arsenal");

        mockMvc.perform(post("/api/event-outcomes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isAccepted());

        verify(eventOutcomeService).publishEventOutcome(any(EventOutcomeRequest.class));
    }

    @Test
    void returns400WhenEventIdIsMissing() throws Exception {
        String body = """
            {"eventName": "Arsenal vs Chelsea", "eventWinnerId": "team-arsenal"}
            """;

        mockMvc.perform(post("/api/event-outcomes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void returns400WhenEventWinnerIdIsMissing() throws Exception {
        String body = """
            {"eventId": "event-100", "eventName": "Arsenal vs Chelsea"}
            """;

        mockMvc.perform(post("/api/event-outcomes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }
}
