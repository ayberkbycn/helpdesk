package edu.cbu.team11.helpdesk.api;

import com.jayway.jsonpath.JsonPath;
import edu.cbu.team11.helpdesk.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API tests for US-12 / SR-15 (HD-14): the manager's dashboard.
 * Other test classes share the database, so the open-ticket test compares the count before and after its own
 * assignment instead of checking an exact total.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers
class TicketDashboardApiTest {

    private static final String VALID_TICKET = """
            {"title": "Projector broken", "category": "HARDWARE",
             "description": "Projector does not turn on", "location": "Building B, Room 204"}
            """;

    @Autowired
    private MockMvc mockMvc;

    private String createTicket() throws Exception {
        return mockMvc.perform(post("/api/tickets").header("X-User", "requester1")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TICKET))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private long openTicketsOf(String technician) throws Exception {
        String body = mockMvc.perform(get("/api/tickets/dashboard").header("X-User", "manager1"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        Map<String, Integer> perTechnician = JsonPath.read(body, "$.openTicketsPerTechnician");
        return perTechnician.getOrDefault(technician, 0);
    }

    // US-12 criterion 1
    @Test
    void managerSeesAnAssignmentInTheOpenTicketsOfTheTechnician() throws Exception {
        long before = openTicketsOf("tech2");
        String ticket = createTicket();
        mockMvc.perform(post(ticket + "/assign").header("X-User", "manager1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technician\": \"tech2\"}"))
                .andExpect(status().isOk());

        assertEquals(before + 1, openTicketsOf("tech2"));
    }

    // US-12 criterion 2 and CHG-01: the three counts are part of the answer
    @Test
    void dashboardHasTheOverdueEscalatedAndClosedCounts() throws Exception {
        mockMvc.perform(get("/api/tickets/dashboard").header("X-User", "manager1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdueTickets").isNumber())
                .andExpect(jsonPath("$.escalatedTickets").isNumber())
                .andExpect(jsonPath("$.closedInLast7Days").isNumber());
    }

    // US-12 criterion 3
    @Test
    void technicianAndRequesterCannotOpenTheDashboard() throws Exception {
        mockMvc.perform(get("/api/tickets/dashboard").header("X-User", "tech1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
        mockMvc.perform(get("/api/tickets/dashboard").header("X-User", "requester1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }
}
