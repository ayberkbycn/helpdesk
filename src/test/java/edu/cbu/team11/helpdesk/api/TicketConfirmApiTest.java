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
 * API tests for confirming a resolved ticket (US-08). Same setup as TicketApiTest:
 * requests run against a real PostgreSQL database started by Testcontainers.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class TicketConfirmApiTest {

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

    /** A ticket of requester1 that tech1 has resolved. */
    private String resolvedTicket() throws Exception {
        String ticket = createTicket();
        send(ticket + "/assign", "manager1", "{\"technician\": \"tech1\"}").andExpect(status().isOk());
        send(ticket + "/start", "tech1", "{}").andExpect(status().isOk());
        send(ticket + "/resolve", "tech1", "{\"note\": \"Replaced the projector lamp\"}")
                .andExpect(status().isOk());
        return ticket;
    }

    @Test
    void ownerConfirmsResolvedTicketAndItIsStoredAsClosed() throws Exception {
        String ticket = resolvedTicket();

        send(ticket + "/confirm", "requester1", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        mockMvc.perform(get(ticket).header("X-User", "requester1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void managerClosesResolvedTicket() throws Exception {
        String ticket = resolvedTicket();

        send(ticket + "/confirm", "manager1", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void otherRequesterCannotConfirm() throws Exception {
        String ticket = resolvedTicket();

        send(ticket + "/confirm", "requester2", "{}")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));

        mockMvc.perform(get(ticket).header("X-User", "requester1"))
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }

    @Test
    void newTicketCannotBeConfirmed() throws Exception {
        String ticket = createTicket();

        send(ticket + "/confirm", "requester1", "{}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INVALID_STATUS_TRANSITION"))
                .andExpect(jsonPath("$.message").value("Cannot change status from NEW to CLOSED"));
    }
}
