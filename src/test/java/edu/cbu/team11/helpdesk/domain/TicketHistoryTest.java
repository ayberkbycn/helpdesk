package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** HD-17 / SR-16 (US-14): every status change is recorded with old status, new status, user and time. */
class TicketHistoryTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);

    // US-14 criterion 1
    @Test
    void creationAndAssignmentAreRecorded() {
        Ticket ticket = TicketFixtures.newTicket();
        Clock assignClock = TicketFixtures.clockAt("2026-12-21T10:00");

        ticket.assign(technician, manager, assignClock);

        assertEquals(List.of(
                new StatusChange(null, TicketStatus.NEW, "Requester", TicketFixtures.CLOCK.instant()),
                new StatusChange(TicketStatus.NEW, TicketStatus.ASSIGNED, "Manager", assignClock.instant())),
                ticket.getHistory());
    }

    // US-14 criteria 1 and 2: the whole workflow, in time order
    @Test
    void everyStatusChangeOfTheWorkflowIsRecordedInTimeOrder() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.clockAt("2026-12-21T10:00"));
        ticket.startWork(technician, TicketFixtures.clockAt("2026-12-21T10:10"));
        ticket.resolve("Replaced the lamp", technician, TicketFixtures.clockAt("2026-12-21T11:00"));
        ticket.reopen(TicketFixtures.REQUESTER, TicketFixtures.clockAt("2026-12-21T12:00"));
        ticket.startWork(technician, TicketFixtures.clockAt("2026-12-21T13:00"));
        ticket.resolve("Replaced the cable as well", technician, TicketFixtures.clockAt("2026-12-21T14:00"));
        ticket.confirm(TicketFixtures.REQUESTER, TicketFixtures.clockAt("2026-12-21T15:00"));

        assertEquals(List.of(
                new StatusChange(null, TicketStatus.NEW, "Requester", TicketFixtures.CLOCK.instant()),
                change(TicketStatus.NEW, TicketStatus.ASSIGNED, "Manager", "2026-12-21T10:00"),
                change(TicketStatus.ASSIGNED, TicketStatus.IN_PROGRESS, "Tech", "2026-12-21T10:10"),
                change(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, "Tech", "2026-12-21T11:00"),
                change(TicketStatus.RESOLVED, TicketStatus.REOPENED, "Requester", "2026-12-21T12:00"),
                change(TicketStatus.REOPENED, TicketStatus.IN_PROGRESS, "Tech", "2026-12-21T13:00"),
                change(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, "Tech", "2026-12-21T14:00"),
                change(TicketStatus.RESOLVED, TicketStatus.CLOSED, "Requester", "2026-12-21T15:00")),
                ticket.getHistory());
    }

    @Test
    void cancellationIsRecorded() {
        Ticket ticket = TicketFixtures.newTicket();

        ticket.cancel(TicketFixtures.REQUESTER, TicketFixtures.clockAt("2026-12-21T10:00"));

        assertEquals(change(TicketStatus.NEW, TicketStatus.CANCELLED, "Requester", "2026-12-21T10:00"),
                last(ticket));
    }

    // SR-13: the automatic close is recorded with the user "system"
    @Test
    void automaticCloseIsRecordedAsSystem() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.clockAt("2026-12-14T09:00"));
        ticket.startWork(technician, TicketFixtures.clockAt("2026-12-14T09:30"));
        ticket.resolve("Replaced the lamp", technician, TicketFixtures.clockAt("2026-12-14T10:00"));

        ticket.autoClose(TicketFixtures.clockAt("2026-12-21T10:00"));

        assertEquals(change(TicketStatus.RESOLVED, TicketStatus.CLOSED, "system", "2026-12-21T10:00"), last(ticket));
    }

    @Test
    void genericStatusChangeIsRecordedAsSystem() {
        Ticket ticket = TicketFixtures.newTicket();

        ticket.changeStatus(TicketStatus.CANCELLED, TicketFixtures.clockAt("2026-12-21T10:00"));

        assertEquals(change(TicketStatus.NEW, TicketStatus.CANCELLED, "system", "2026-12-21T10:00"), last(ticket));
    }

    // A rejected request changes nothing, so it adds no history (common rule of the project).
    @Test
    void rejectedRequestAddsNoHistory() {
        Ticket ticket = TicketFixtures.newTicket();
        List<StatusChange> before = ticket.getHistory();

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.assign(technician, TicketFixtures.REQUESTER, TicketFixtures.clockAt("2026-12-21T10:00")));
        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.startWork(technician, TicketFixtures.clockAt("2026-12-21T10:00")));

        assertEquals(before, ticket.getHistory());
    }

    // CHG-02: a reassignment is a status change from the current status to Assigned
    @Test
    void reassignmentIsRecorded() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.clockAt("2026-12-21T10:00"));
        ticket.startWork(technician, TicketFixtures.clockAt("2026-12-21T10:10"));

        ticket.assign(new User("Other Tech", Role.TECHNICIAN), manager, TicketFixtures.clockAt("2026-12-21T11:00"));

        assertEquals(change(TicketStatus.IN_PROGRESS, TicketStatus.ASSIGNED, "Manager", "2026-12-21T11:00"),
                last(ticket));
    }

    @Test
    void historyCannotBeChangedFromOutside() {
        Ticket ticket = TicketFixtures.newTicket();

        assertThrows(UnsupportedOperationException.class, () -> ticket.getHistory().clear());
        assertEquals(1, ticket.getHistory().size());
    }

    private static StatusChange change(TicketStatus from, TicketStatus to, String user, String localTime) {
        return new StatusChange(from, to, user, TicketFixtures.clockAt(localTime).instant());
    }

    private static StatusChange last(Ticket ticket) {
        List<StatusChange> history = ticket.getHistory();
        return history.get(history.size() - 1);
    }
}
