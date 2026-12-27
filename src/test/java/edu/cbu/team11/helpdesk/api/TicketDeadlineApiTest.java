package edu.cbu.team11.helpdesk.api;

import edu.cbu.team11.helpdesk.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API tests for deadlines and the overdue flag (US-11, SR-04, SR-12). Requests run against a real PostgreSQL
 * database (Testcontainers). The application reads the time from a clock that this test controls (SR-11).
 * 2026-12-21 is a Monday; times are set in Europe/Istanbul local time and returned in UTC, three hours earlier.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class TicketDeadlineApiTest {

    /** Takes the place of the system clock of the application in this test class. */
    @TestConfiguration(proxyBeanMethods = false)
    static class TestClockConfiguration {

        @Bean
        @Primary
        TestClock testClock() {
            return new TestClock();
        }
    }

    /** A clock that stands still until the test moves it. */
    static class TestClock extends Clock {

        private volatile Instant now = Instant.parse("2026-12-21T06:00:00Z");

        void setTo(String localDateTime) {
            now = LocalDateTime.parse(localDateTime).atZone(ZoneId.of("Europe/Istanbul")).toInstant();
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    private static final String VALID_TICKET = """
            {"title": "Projector broken", "category": "HARDWARE",
             "description": "Projector does not turn on", "location": "Building B, Room 204"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestClock clock;

    /** Creates a ticket as requester1 and returns its address, for example /api/tickets/7. */
    private String createTicket() throws Exception {
        return mockMvc.perform(post("/api/tickets").header("X-User", "requester1")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TICKET))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private ResultActions setHighPriority(String ticket) throws Exception {
        return mockMvc.perform(put(ticket + "/priority").header("X-User", "manager1")
                .contentType(MediaType.APPLICATION_JSON).content("{\"priority\": \"HIGH\"}"));
    }

    @Test
    void settingThePriorityReturnsBothDeadlines() throws Exception {
        String ticket = createTicket();
        clock.setTo("2026-12-21T10:00");

        setHighPriority(ticket)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseDeadline").value("2026-12-21T08:00:00Z"))
                .andExpect(jsonPath("$.resolutionDeadline").value("2026-12-22T07:00:00Z"))
                .andExpect(jsonPath("$.overdue").value(false));
    }

    @Test
    void ticketIsOverdueAfterTheResponseDeadlineUntilItIsAssigned() throws Exception {
        String ticket = createTicket();
        clock.setTo("2026-12-21T10:00");
        setHighPriority(ticket).andExpect(status().isOk());

        clock.setTo("2026-12-21T11:01");
        mockMvc.perform(get(ticket).header("X-User", "manager1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.responseDeadline").value("2026-12-21T08:00:00Z"))
                .andExpect(jsonPath("$.overdue").value(true));

        mockMvc.perform(post(ticket + "/assign").header("X-User", "manager1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technician\": \"tech1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdue").value(false));
    }

    @Test
    void ticketWithoutPriorityHasNoDeadlinesAndIsNotOverdue() throws Exception {
        String ticket = createTicket();
        clock.setTo("2027-06-01T10:00");

        mockMvc.perform(get(ticket).header("X-User", "requester1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdue").value(false))
                .andExpect(jsonPath("$.responseDeadline").value(nullValue()))
                .andExpect(jsonPath("$.resolutionDeadline").value(nullValue()));
    }

    @Test
    void overdueTicketIsEscalatedAfterTheDelayOfItsPriority() throws Exception {
        // SR-17 (CHG-01): a High ticket is escalated one working hour after the missed deadline.
        String ticket = createTicket();
        clock.setTo("2026-12-21T10:00");
        setHighPriority(ticket).andExpect(status().isOk());

        clock.setTo("2026-12-21T11:01");
        mockMvc.perform(get(ticket).header("X-User", "manager1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdue").value(true))
                .andExpect(jsonPath("$.escalated").value(false));

        clock.setTo("2026-12-21T12:01");
        mockMvc.perform(get(ticket).header("X-User", "manager1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.escalated").value(true));

        mockMvc.perform(post(ticket + "/assign").header("X-User", "manager1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technician\": \"tech1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.escalated").value(false));
    }
}
