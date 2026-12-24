package edu.cbu.team11.helpdesk.acceptance;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Acceptance tests for the main ticket workflow (HD-33). Each test follows one user scenario from start to end
 * through the HTTP API, with the synthetic users of UserDirectory and a real PostgreSQL database
 * (Testcontainers). Every step checks the answer the user gets; the final state is read back from the database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class TicketAcceptanceTest {

    private static final String TICKET = """
            {"title": "Projector broken", "category": "HARDWARE",
             "description": "Projector does not turn on", "location": "Building B, Room 204"}
            """;

    private static final String NOTE = "{\"note\": \"Replaced the projector lamp\"}";

    @Autowired
    private MockMvc mockMvc;

    private ResultActions post_(String path, String user, String body) throws Exception {
        return mockMvc.perform(post(path).header("X-User", user)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions read(String ticket, String user) throws Exception {
        return mockMvc.perform(get(ticket).header("X-User", user));
    }

    private String createTicket() throws Exception {
        return post_("/api/tickets", "requester1", TICKET)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andReturn().getResponse().getHeader("Location");
    }

    /**
     * Scenario S1 (SRS section 8): normal ticket life.
     * A requester reports a problem, the manager sets priority and assigns a technician, the technician works on it
     * and resolves it, and the requester confirms. The ticket ends Closed with its note kept.
     */
    @Test
    void ticketGoesFromReportToClosed() throws Exception {
        String ticket = createTicket();

        mockMvc.perform(put(ticket + "/priority").header("X-User", "manager1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"priority\": \"HIGH\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("HIGH"));
        post_(ticket + "/assign", "manager1", "{\"technician\": \"tech1\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"));
        post_(ticket + "/start", "tech1", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        post_(ticket + "/resolve", "tech1", NOTE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
        post_(ticket + "/confirm", "requester1", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        read(ticket, "requester1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.assignee").value("tech1"))
                .andExpect(jsonPath("$.resolutionNote").value("Replaced the projector lamp"));
    }

    /**
     * Scenario S2 (SRS section 8): the reopen limit is reached.
     * The fix fails twice, so the requester reopens twice and the technician resolves again each time. A third reopen
     * is refused with REOPEN_LIMIT_REACHED and changes nothing; the manager then closes the ticket.
     */
    @Test
    void reopenLimitIsReachedAndTheManagerClosesTheTicket() throws Exception {
        String ticket = createTicket();
        post_(ticket + "/assign", "manager1", "{\"technician\": \"tech1\"}").andExpect(status().isOk());
        post_(ticket + "/start", "tech1", "{}").andExpect(status().isOk());
        post_(ticket + "/resolve", "tech1", NOTE).andExpect(status().isOk());

        for (int reopen = 1; reopen <= 2; reopen++) {
            post_(ticket + "/reopen", "requester1", "{}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.reopenCount").value(reopen));
            post_(ticket + "/start", "tech1", "{}").andExpect(status().isOk());
            post_(ticket + "/resolve", "tech1", NOTE).andExpect(status().isOk());
        }

        post_(ticket + "/reopen", "requester1", "{}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("REOPEN_LIMIT_REACHED"));
        read(ticket, "requester1")
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.reopenCount").value(2));

        post_(ticket + "/confirm", "manager1", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    /**
     * A reopened ticket that is no longer needed (US-13 criteria 4 and 5, DT-1 row 8).
     * The requester reopens; neither the requester nor the technician may close it, and each refusal leaves it
     * Reopened; the manager closes it.
     */
    @Test
    void onlyTheManagerClosesAReopenedTicket() throws Exception {
        String ticket = createTicket();
        post_(ticket + "/assign", "manager1", "{\"technician\": \"tech1\"}").andExpect(status().isOk());
        post_(ticket + "/start", "tech1", "{}").andExpect(status().isOk());
        post_(ticket + "/resolve", "tech1", NOTE).andExpect(status().isOk());
        post_(ticket + "/reopen", "requester1", "{}").andExpect(status().isOk());

        post_(ticket + "/confirm", "requester1", "{}").andExpect(status().isForbidden());
        post_(ticket + "/confirm", "tech1", "{}").andExpect(status().isForbidden());
        read(ticket, "requester1").andExpect(jsonPath("$.status").value("REOPENED"));

        post_(ticket + "/confirm", "manager1", "{}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
        read(ticket, "manager1").andExpect(jsonPath("$.status").value("CLOSED"));
    }
}
