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
 * API tests for reopening a resolved ticket (US-09). Same setup as TicketApiTest:
 * requests run against a real PostgreSQL database started by Testcontainers.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class TicketReopenApiTest {

    private static final String VALID_TICKET = """
            {"title": "Projector broken", "category": "HARDWARE",
             "description": "Projector does not turn on", "location": "Building B, Room 204"}
            """;

    private static final String NOTE = "{\"note\": \"Replaced the projector lamp\"}";

    @Autowired
    private MockMvc mockMvc;

    private ResultActions send(String path, String user, String body) throws Exception {
        return mockMvc.perform(post(path).header("X-User", user)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    /** A ticket of requester1 that tech1 has resolved. Returns its address, for example /api/tickets/7. */
    private String resolvedTicket() throws Exception {
        String ticket = send("/api/tickets", "requester1", VALID_TICKET)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        send(ticket + "/assign", "manager1", "{\"technician\": \"tech1\"}").andExpect(status().isOk());
        send(ticket + "/start", "tech1", "{}").andExpect(status().isOk());
        send(ticket + "/resolve", "tech1", NOTE).andExpect(status().isOk());
        return ticket;
    }

    /** Owner reopens, tech1 starts work again and resolves again. */
    private void reopenAndResolveAgain(String ticket) throws Exception {
        send(ticket + "/reopen", "requester1", "{}").andExpect(status().isOk());
        send(ticket + "/start", "tech1", "{}").andExpect(status().isOk());
        send(ticket + "/resolve", "tech1", NOTE).andExpect(status().isOk());
    }

    @Test
    void ownerReopensResolvedTicketAndItIsStored() throws Exception {
        String ticket = resolvedTicket();

        send(ticket + "/reopen", "requester1", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REOPENED"))
                .andExpect(jsonPath("$.reopenCount").value(1))
                .andExpect(jsonPath("$.assignee").value("tech1"));

        mockMvc.perform(get(ticket).header("X-User", "requester1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REOPENED"))
                .andExpect(jsonPath("$.reopenCount").value(1));
    }

    @Test
    void reopenedTicketCanBeWorkedOnAndResolvedAgain() throws Exception {
        String ticket = resolvedTicket();
        send(ticket + "/reopen", "requester1", "{}").andExpect(status().isOk());

        send(ticket + "/start", "tech1", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        send(ticket + "/resolve", "tech1", NOTE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.reopenCount").value(1));
    }

    @Test
    void thirdReopenIsRejectedAndTheTicketStaysResolved() throws Exception {
        String ticket = resolvedTicket();
        reopenAndResolveAgain(ticket);
        reopenAndResolveAgain(ticket);

        send(ticket + "/reopen", "requester1", "{}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("REOPEN_LIMIT_REACHED"));

        mockMvc.perform(get(ticket).header("X-User", "requester1"))
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.reopenCount").value(2));
    }

    @Test
    void managerCannotReopen() throws Exception {
        String ticket = resolvedTicket();

        send(ticket + "/reopen", "manager1", "{}")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    void closedTicketCannotBeReopened() throws Exception {
        String ticket = resolvedTicket();
        send(ticket + "/confirm", "requester1", "{}").andExpect(status().isOk());

        send(ticket + "/reopen", "requester1", "{}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INVALID_STATUS_TRANSITION"))
                .andExpect(jsonPath("$.message").value("Cannot change status from CLOSED to REOPENED"));
    }
}
