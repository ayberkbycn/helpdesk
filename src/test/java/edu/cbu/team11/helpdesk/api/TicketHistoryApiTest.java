package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** API tests for US-14 / SR-16 (HD-17): the status history of a ticket. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers
class TicketHistoryApiTest {

    private static final String VALID_TICKET = """
            {"title": "Projector broken", "category": "HARDWARE",
             "description": "Projector does not turn on", "location": "Building B, Room 204"}
            """;

    @Autowired
    private MockMvc mockMvc;

    /** Creates a ticket as requester1, assigns it to tech1 and starts work; returns its address. */
    private String ticketInProgress() throws Exception {
        String ticket = mockMvc.perform(post("/api/tickets").header("X-User", "requester1")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TICKET))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        mockMvc.perform(post(ticket + "/assign").header("X-User", "manager1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technician\": \"tech1\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post(ticket + "/start").header("X-User", "tech1"))
                .andExpect(status().isOk());
        return ticket;
    }

    // US-14 criteria 1 and 2
    @Test
    void ownerSeesTheStatusHistoryInTimeOrder() throws Exception {
        String ticket = ticketInProgress();

        mockMvc.perform(get(ticket + "/history").header("X-User", "requester1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].fromStatus").value(nullValue()))
                .andExpect(jsonPath("$[0].toStatus").value("NEW"))
                .andExpect(jsonPath("$[0].changedBy").value("requester1"))
                .andExpect(jsonPath("$[1].fromStatus").value("NEW"))
                .andExpect(jsonPath("$[1].toStatus").value("ASSIGNED"))
                .andExpect(jsonPath("$[1].changedBy").value("manager1"))
                .andExpect(jsonPath("$[2].toStatus").value("IN_PROGRESS"))
                .andExpect(jsonPath("$[2].changedBy").value("tech1"))
                .andExpect(jsonPath("$[2].changedAt").isNotEmpty());
    }

    // US-02 / SR-14: the history is visible to the same users as the ticket
    @Test
    void otherRequesterCannotSeeTheHistory() throws Exception {
        String ticket = ticketInProgress();

        mockMvc.perform(get(ticket + "/history").header("X-User", "requester2"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }
}
