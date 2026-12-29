package edu.cbu.team11.helpdesk.domain;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketResolveTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);
    private final Clock resolveClock = Clock.fixed(Instant.parse("2026-12-18T11:30:00Z"), ZoneOffset.UTC);

    private Ticket ticketInProgress() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);
        return ticket;
    }

    @Test
    void assignedTechnicianResolvesTicketInProgress() {
        Ticket ticket = ticketInProgress();

        ticket.resolve("Replaced the projector lamp", technician, resolveClock);

        assertEquals(TicketStatus.RESOLVED, ticket.getStatus());
    }

    @Test
    void resolvingRecordsNoteAndResolutionTime() {
        Ticket ticket = ticketInProgress();

        ticket.resolve("Replaced the projector lamp", technician, resolveClock);

        assertEquals("Replaced the projector lamp", ticket.getResolutionNote());
        assertEquals(Instant.parse("2026-12-18T11:30:00Z"), ticket.getResolvedAt());
    }

    @Test
    void ticketCannotBeResolvedWithBlankNote() {
        Ticket ticket = ticketInProgress();

        MissingFieldsException exception = assertThrows(MissingFieldsException.class,
                () -> ticket.resolve("   ", technician, resolveClock));

        assertEquals(List.of("resolutionNote"), exception.getMissingFields());
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
        assertNull(ticket.getResolvedAt());
    }

    @Test
    void ticketCannotBeResolvedWithoutNote() {
        Ticket ticket = ticketInProgress();

        assertThrows(MissingFieldsException.class,
                () -> ticket.resolve(null, technician, resolveClock));
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
        assertNull(ticket.getResolvedAt());
    }

    @Test
    void otherTechnicianCannotResolve() {
        Ticket ticket = ticketInProgress();
        User otherTechnician = new User("Other Tech", Role.TECHNICIAN);

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.resolve("Replaced the projector lamp", otherTechnician, resolveClock));
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
        assertNull(ticket.getResolvedAt());
    }

    @Test
    void managerCannotResolve() {
        Ticket ticket = ticketInProgress();

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.resolve("Replaced the projector lamp", manager, resolveClock));
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
        assertNull(ticket.getResolvedAt());
    }

    @Test
    void assignedTicketCannotBeResolvedBeforeWorkStarts() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.resolve("Replaced the projector lamp", technician, resolveClock));
        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertNull(ticket.getResolvedAt());
    }

    @Test
    void resolvedTicketCannotBeResolvedAgain() {
        Ticket ticket = ticketInProgress();
        ticket.resolve("Replaced the projector lamp", technician, resolveClock);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.resolve("Second note", technician, resolveClock));
        assertEquals(TicketStatus.RESOLVED, ticket.getStatus());
        assertEquals("Replaced the projector lamp", ticket.getResolutionNote());
    }
}
