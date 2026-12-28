package edu.cbu.team11.helpdesk.application;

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
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test of the auto-close job (US-10, SR-13, HD-15) with the database. The tickets go through the API;
 * the job is called directly instead of waiting for the hourly schedule. The application reads the time from a
 * clock that this test controls, as in TicketDeadlineApiTest.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers
class AutoCloseJobTest {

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

        private volatile Instant now = Instant.parse("2026-12-21T07:00:00Z");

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

    @Autowired
    private AutoCloseJob job;

    /** Creates a ticket and brings it to Resolved at the current time of the test clock; returns its address. */
    private String resolvedTicket() throws Exception {
        String ticket = mockMvc.perform(post("/api/tickets").header("X-User", "requester1")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_TICKET))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        mockMvc.perform(post(ticket + "/assign").header("X-User", "manager1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technician\": \"tech1\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post(ticket + "/start").header("X-User", "tech1"))
                .andExpect(status().isOk());
        mockMvc.perform(post(ticket + "/resolve").header("X-User", "tech1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"note\": \"Replaced the cable\"}"))
                .andExpect(status().isOk());
        return ticket;
    }

    // US-10 criteria 1 and 2
    @Test
    void jobClosesTicketsResolvedSevenDaysAgoAndKeepsYoungerOnes() throws Exception {
        clock.setTo("2026-12-21T10:00");
        String resolvedSevenDaysBefore = resolvedTicket();
        clock.setTo("2026-12-22T10:00");
        String resolvedSixDaysBefore = resolvedTicket();

        clock.setTo("2026-12-28T10:00");
        job.run();

        mockMvc.perform(get(resolvedSevenDaysBefore).header("X-User", "manager1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
        mockMvc.perform(get(resolvedSixDaysBefore).header("X-User", "manager1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }
}
