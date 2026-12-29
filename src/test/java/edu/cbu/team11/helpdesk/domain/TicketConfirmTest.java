package edu.cbu.team11.helpdesk.domain;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketConfirmTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);
    private final Clock resolveClock = Clock.fixed(Instant.parse("2026-12-18T11:30:00Z"), ZoneOffset.UTC);

    private Ticket ticketInProgress() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);
        return ticket;
    }

    private Ticket resolvedTicket() {
        Ticket ticket = ticketInProgress();
        ticket.resolve("Replaced the projector lamp", technician, resolveClock);
        return ticket;
    }

    @Test
    void ownerConfirmsResolvedTicket() {
        Ticket ticket = resolvedTicket();

        ticket.confirm(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);

        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }

    @Test
    void managerClosesResolvedTicket() {
        Ticket ticket = resolvedTicket();

        ticket.confirm(manager, TicketFixtures.CLOCK);

        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }

    @Test
    void otherRequesterCannotConfirm() {
        Ticket ticket = resolvedTicket();
        User otherRequester = new User("Other Requester", Role.REQUESTER);

        assertThrows(UnauthorizedActionException.class, () -> ticket.confirm(otherRequester, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.RESOLVED, ticket.getStatus());
    }

    @Test
    void assignedTechnicianCannotConfirm() {
        Ticket ticket = resolvedTicket();

        assertThrows(UnauthorizedActionException.class, () -> ticket.confirm(technician, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.RESOLVED, ticket.getStatus());
    }

    @Test
    void ticketInProgressCannotBeConfirmed() {
        Ticket ticket = ticketInProgress();

        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.confirm(TicketFixtures.REQUESTER, TicketFixtures.CLOCK));

        assertEquals("Cannot change status from IN_PROGRESS to CLOSED", exception.getMessage());
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    void closedTicketCannotBeConfirmedAgain() {
        Ticket ticket = resolvedTicket();
        ticket.confirm(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);

        assertThrows(InvalidStatusTransitionException.class, () -> ticket.confirm(manager, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }

    // HD-14 / SR-15: the dashboard counts tickets closed in the last 7 days, so the closing time is stored.
    @Test
    void confirmRecordsTheClosingTime() {
        Ticket ticket = resolvedTicket();
        Clock confirmClock = TicketFixtures.clockAt("2026-12-21T10:00");

        ticket.confirm(TicketFixtures.REQUESTER, confirmClock);

        assertEquals(confirmClock.instant(), ticket.getClosedAt());
    }
}
