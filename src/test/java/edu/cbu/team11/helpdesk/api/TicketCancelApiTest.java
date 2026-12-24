package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API tests for cancelling a ticket (US-03, SR-10). Same setup as TicketApiTest:
 * requests run against a real PostgreSQL database started by Testcontainers.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class TicketCancelApiTest {

    private static final String VALID_TICKET = """
            {"title": "Projector broken", "category": "HARDWARE",
             "description": "Projector does not turn on", "location": "Building B, Room 204"}
            """;

    @Autowired
    private MockMvc mockMvc;

    private ResultActions send(String path, String user, String body) throws Exception {
        return mockMvc.perform(post(path).header("X-User", user)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    /** Creates a ticket as requester1 and returns its address, for example /api/tickets/7. */
    private String createTicket() throws Exception {
        return send("/api/tickets", "requester1", VALID_TICKET)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    @Test
    void ownerCancelsNewTicketAndItIsStored() throws Exception {
        String ticket = createTicket();

        send(ticket + "/cancel", "requester1", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(get(ticket).header("X-User", "requester1"))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void assignedTicketCannotBeCancelled() throws Exception {
        String ticket = createTicket();
        send(ticket + "/assign", "manager1", "{\"technician\": \"tech1\"}").andExpect(status().isOk());

        send(ticket + "/cancel", "requester1", "{}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INVALID_STATUS_TRANSITION"))
                .andExpect(jsonPath("$.message").value("Cannot change status from ASSIGNED to CANCELLED"));
    }

    @Test
    void otherRequesterCannotCancel() throws Exception {
        String ticket = createTicket();

        send(ticket + "/cancel", "requester2", "{}")
                .andExpect(status().isForbidden());

        mockMvc.perform(get(ticket).header("X-User", "requester1"))
                .andExpect(jsonPath("$.status").value("NEW"));
    }
}
