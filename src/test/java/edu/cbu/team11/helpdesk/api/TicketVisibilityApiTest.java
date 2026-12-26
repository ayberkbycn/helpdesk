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

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API tests for US-02 / SR-14 / NFR-02: a requester sees only their own tickets.
 * Other test classes share the database, so the list tests check ownership and the IDs created here
 * instead of an exact total.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class TicketVisibilityApiTest {

    private static final String VALID_TICKET = """
            {"title": "Projector broken", "category": "HARDWARE",
             "description": "Projector does not turn on", "location": "Building B, Room 204"}
            """;

    @Autowired
    private MockMvc mockMvc;

    /** Creates a ticket as the given user and returns its ID. */
    private int createTicket(String user) throws Exception {
        String location = mockMvc.perform(post("/api/tickets").header("X-User", user)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TICKET))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        return Integer.parseInt(location.substring(location.lastIndexOf('/') + 1));
    }

    // US-02 criterion 2
    @Test
    void otherRequesterCannotOpenTicket() throws Exception {
        int id = createTicket("requester1");

        mockMvc.perform(get("/api/tickets/" + id).header("X-User", "requester2"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    // US-02 criterion 1
    @Test
    void requesterListsOnlyTheirOwnTickets() throws Exception {
        int first = createTicket("requester3");
        int second = createTicket("requester3");
        int third = createTicket("requester3");
        int othersTicket = createTicket("requester1");

        mockMvc.perform(get("/api/tickets").header("X-User", "requester3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].owner", everyItem(is("requester3"))))
                .andExpect(jsonPath("$[*].id", hasItems(first, second, third)))
                .andExpect(jsonPath("$[*].id", not(hasItem(othersTicket))));
    }

    @Test
    void managerListsTicketsOfAllRequesters() throws Exception {
        int ofRequester1 = createTicket("requester1");
        int ofRequester2 = createTicket("requester2");

        mockMvc.perform(get("/api/tickets").header("X-User", "manager1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItems(ofRequester1, ofRequester2)));
    }
}
