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

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API tests: HTTP requests go through the controller, the service and a real PostgreSQL database
 * (started by Testcontainers). Skipped when Docker is not available; always run in CI.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class TicketApiTest {

    private static final String VALID_TICKET = """
            {"title": "Projector broken", "category": "HARDWARE",
             "description": "Projector does not turn on", "location": "Building B, Room 204"}
            """;

    @Autowired
    private MockMvc mockMvc;

    private ResultActions createTicket(String user, String body) throws Exception {
        return mockMvc.perform(post("/api/tickets").header("X-User", user)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void requesterCreatesTicket() throws Exception {
        createTicket("requester1", VALID_TICKET)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.owner").value("requester1"))
                .andExpect(jsonPath("$.title").value("Projector broken"))
                .andExpect(jsonPath("$.category").value("HARDWARE"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    void createdTicketCanBeReadBack() throws Exception {
        String location = createTicket("requester1", VALID_TICKET)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location).header("X-User", "requester1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Projector broken"))
                .andExpect(jsonPath("$.description").value("Projector does not turn on"))
                .andExpect(jsonPath("$.location").value("Building B, Room 204"))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.owner").value("requester1"));
    }

    @Test
    void priorityInTheCreateRequestIsIgnored() throws Exception {
        String body = """
                {"title": "Projector broken", "category": "HARDWARE", "priority": "HIGH",
                 "description": "Projector does not turn on", "location": "Building B, Room 204"}
                """;

        createTicket("requester1", body)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priority").value(nullValue()));
    }

    @Test
    void ticketWithMissingFieldsIsRejectedWithTheirNames() throws Exception {
        String body = """
                {"title": "", "category": "HARDWARE", "description": "Projector does not turn on"}
                """;

        createTicket("requester1", body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("MISSING_FIELDS"))
                .andExpect(jsonPath("$.missingFields[0]").value("title"))
                .andExpect(jsonPath("$.missingFields[1]").value("location"));
    }

    @Test
    void ticketWithUnknownCategoryIsRejected() throws Exception {
        String body = """
                {"title": "Chair broken", "category": "FURNITURE",
                 "description": "Chair leg is loose", "location": "Building B, Room 204"}
                """;

        createTicket("requester1", body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("UNKNOWN_CATEGORY"));
    }

    @Test
    void requestWithoutUserHeaderIsRejected() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TICKET))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNKNOWN_USER"));
    }

    @Test
    void requestFromUnknownUserIsRejected() throws Exception {
        createTicket("nobody", VALID_TICKET)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNKNOWN_USER"));
    }

    @Test
    void unknownTicketIsNotFound() throws Exception {
        mockMvc.perform(get("/api/tickets/999999").header("X-User", "requester1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("TICKET_NOT_FOUND"));
    }
}
