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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API tests for the ticket workflow: set priority, assign, start work, resolve.
 * Requests run against a real PostgreSQL database (Testcontainers), as in TicketApiTest.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class TicketWorkflowApiTest {

    private static final String VALID_TICKET = """
            {"title": "Projector broken", "category": "HARDWARE",
             "description": "Projector does not turn on", "location": "Building B, Room 204"}
            """;

    @Autowired
    private MockMvc mockMvc;

    /** Creates a ticket as requester1 and returns its address, for example /api/tickets/7. */
    private String createTicket() throws Exception {
        return mockMvc.perform(post("/api/tickets").header("X-User", "requester1")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TICKET))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private ResultActions setPriority(String ticket, String user, String priority) throws Exception {
        return mockMvc.perform(put(ticket + "/priority").header("X-User", user)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"priority\": \"" + priority + "\"}"));
    }

    private ResultActions assign(String ticket, String user, String technician) throws Exception {
        return mockMvc.perform(post(ticket + "/assign").header("X-User", user)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"technician\": \"" + technician + "\"}"));
    }

    private ResultActions startWork(String ticket, String user) throws Exception {
        return mockMvc.perform(post(ticket + "/start").header("X-User", user));
    }

    private ResultActions resolve(String ticket, String user, String note) throws Exception {
        return mockMvc.perform(post(ticket + "/resolve").header("X-User", user)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"note\": \"" + note + "\"}"));
    }

    @Test
    void managerSetsPriority() throws Exception {
        String ticket = createTicket();

        setPriority(ticket, "manager1", "HIGH")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test
    void requesterCannotSetPriority() throws Exception {
        String ticket = createTicket();

        setPriority(ticket, "requester1", "HIGH")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    void unknownPriorityIsRejected() throws Exception {
        String ticket = createTicket();

        setPriority(ticket, "manager1", "URGENT")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("UNKNOWN_PRIORITY"));
    }

    @Test
    void managerAssignsTicket() throws Exception {
        String ticket = createTicket();

        assign(ticket, "manager1", "tech1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.assignee").value("tech1"));
    }

    @Test
    void technicianCannotAssign() throws Exception {
        String ticket = createTicket();

        assign(ticket, "tech1", "tech1")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    void inactiveTechnicianCannotBeAssigned() throws Exception {
        String ticket = createTicket();

        assign(ticket, "manager1", "tech3")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_ASSIGNEE"));
    }

    @Test
    void unknownTechnicianCannotBeAssigned() throws Exception {
        String ticket = createTicket();

        assign(ticket, "manager1", "nobody")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_ASSIGNEE"));
    }

    // CHG-02 replaces assignedTicketCannotBeAssignedAgain: the manager can reassign an open ticket.
    @Test
    void managerReassignsAssignedTicketToAnotherTechnician() throws Exception {
        String ticket = createTicket();
        assign(ticket, "manager1", "tech1");

        assign(ticket, "manager1", "tech2")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.assignee").value("tech2"));
    }

    @Test
    void ticketCannotBeReassignedToItsCurrentTechnician() throws Exception {
        String ticket = createTicket();
        assign(ticket, "manager1", "tech1");

        assign(ticket, "manager1", "tech1")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("INVALID_ASSIGNEE"));
    }

    @Test
    void assignedTechnicianStartsWork() throws Exception {
        String ticket = createTicket();
        assign(ticket, "manager1", "tech1");

        startWork(ticket, "tech1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void otherTechnicianCannotStartWork() throws Exception {
        String ticket = createTicket();
        assign(ticket, "manager1", "tech1");

        startWork(ticket, "tech2")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    void workCannotStartOnNewTicket() throws Exception {
        String ticket = createTicket();

        startWork(ticket, "tech1")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INVALID_STATUS_TRANSITION"));
    }

    @Test
    void ticketGoesFromNewToResolvedAndIsStored() throws Exception {
        String ticket = createTicket();
        setPriority(ticket, "manager1", "HIGH");
        assign(ticket, "manager1", "tech1");
        startWork(ticket, "tech1");

        resolve(ticket, "tech1", "Replaced the projector lamp")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        mockMvc.perform(get(ticket).header("X-User", "requester1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.assignee").value("tech1"))
                .andExpect(jsonPath("$.resolutionNote").value("Replaced the projector lamp"))
                .andExpect(jsonPath("$.resolvedAt").isNotEmpty());
    }

    @Test
    void resolveWithoutNoteIsRejected() throws Exception {
        String ticket = createTicket();
        assign(ticket, "manager1", "tech1");
        startWork(ticket, "tech1");

        resolve(ticket, "tech1", "   ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("MISSING_FIELDS"))
                .andExpect(jsonPath("$.missingFields[0]").value("resolutionNote"));
    }

    @Test
    void operationOnUnknownTicketIsNotFound() throws Exception {
        startWork("/api/tickets/999999", "tech1")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("TICKET_NOT_FOUND"));
    }
}
