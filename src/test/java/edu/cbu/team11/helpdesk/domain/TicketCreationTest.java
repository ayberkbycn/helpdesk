package edu.cbu.team11.helpdesk.domain;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketCreationTest {

    @Test
    void ticketWithoutTitleIsRejected() {
        assertThrows(MissingFieldsException.class,
                () -> Ticket.create("", Category.HARDWARE,
                        "Projector does not turn on", "Building B, Room 204"));
    }

    @Test
    void ticketWithoutCategoryIsRejected() {
        assertThrows(MissingFieldsException.class,
                () -> Ticket.create("Projector broken", null,
                        "Projector does not turn on", "Building B, Room 204"));
    }

    @Test
    void ticketWithoutDescriptionIsRejected() {
        assertThrows(MissingFieldsException.class,
                () -> Ticket.create("Projector broken", Category.HARDWARE,
                        "   ", "Building B, Room 204"));
    }

    @Test
    void ticketWithoutLocationIsRejected() {
        assertThrows(MissingFieldsException.class,
                () -> Ticket.create("Projector broken", Category.HARDWARE,
                        "Projector does not turn on", null));
    }

    @Test
    void missingFieldsAreReportedByName() {
        MissingFieldsException exception = assertThrows(MissingFieldsException.class,
                () -> Ticket.create("", Category.HARDWARE,
                        "Projector does not turn on", "  "));

        assertEquals(List.of("title", "location"), exception.getMissingFields());
    }

    @Test
    void ticketWithAllMandatoryFieldsIsCreated() {
        Ticket ticket = Ticket.create("Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204");

        assertEquals(TicketStatus.NEW, ticket.getStatus());
    }

    @Test
    void createdTicketKeepsItsFields() {
        Ticket ticket = Ticket.create("Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204");

        assertEquals("Projector broken", ticket.getTitle());
        assertEquals(Category.HARDWARE, ticket.getCategory());
        assertEquals("Projector does not turn on", ticket.getDescription());
        assertEquals("Building B, Room 204", ticket.getLocation());
    }

    @Test
    void newTicketHasNoPriority() {
        Ticket ticket = Ticket.create("Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204");

        assertNull(ticket.getPriority());
    }

    @Test
    void createdTicketIsOwnedByItsRequester() {
        User requester = new User("Requester", Role.REQUESTER);

        Ticket ticket = Ticket.create(requester, "Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204");

        assertEquals(requester, ticket.getOwner());
    }

    @Test
    void createdTicketRecordsItsCreationTime() {
        User requester = new User("Requester", Role.REQUESTER);
        Clock clock = Clock.fixed(Instant.parse("2026-12-18T09:00:00Z"), ZoneOffset.UTC);

        Ticket ticket = Ticket.create(requester, "Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204", clock);

        assertEquals(Instant.parse("2026-12-18T09:00:00Z"), ticket.getCreatedAt());
    }
}
