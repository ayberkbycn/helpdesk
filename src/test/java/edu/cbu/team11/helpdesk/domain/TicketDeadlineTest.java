package edu.cbu.team11.helpdesk.domain;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Deadlines are calculated when the manager sets the priority (SR-04, FS-2, US-11).
 * 2026-12-21 is a Monday, 2026-12-25 a Friday. Times are written in Europe/Istanbul local time.
 */
class TicketDeadlineTest {

    private final User manager = new User("Manager", Role.MANAGER);

    private static Instant at(String localDateTime) {
        return TicketFixtures.clockAt(localDateTime).instant();
    }

    @Test
    void settingThePriorityStoresTheResponseDeadline() {
        Ticket ticket = TicketFixtures.newTicket();

        ticket.setPriority(Priority.HIGH, manager, TicketFixtures.clockAt("2026-12-21T10:00"));

        assertEquals(at("2026-12-21T11:00"), ticket.getResponseDeadline());
    }

    @Test
    void settingThePriorityStoresTheResolutionDeadline() {
        Ticket ticket = TicketFixtures.newTicket();

        ticket.setPriority(Priority.HIGH, manager, TicketFixtures.clockAt("2026-12-21T10:00"));

        assertEquals(at("2026-12-22T10:00"), ticket.getResolutionDeadline());
    }

    @Test
    void highPrioritySetOnFridayAt1700IsDueOnMondayAt0900() {
        // US-11 criterion 3: 30 minutes on Friday and 30 minutes on Monday.
        Ticket ticket = TicketFixtures.newTicket();

        ticket.setPriority(Priority.HIGH, manager, TicketFixtures.clockAt("2026-12-25T17:00"));

        assertEquals(at("2026-12-28T09:00"), ticket.getResponseDeadline());
        assertEquals(at("2026-12-28T17:00"), ticket.getResolutionDeadline());
    }

    @Test
    void mediumPriorityAllowsFourWorkingHoursAndThreeWorkingDays() {
        Ticket ticket = TicketFixtures.newTicket();

        ticket.setPriority(Priority.MEDIUM, manager, TicketFixtures.clockAt("2026-12-21T10:00"));

        assertEquals(at("2026-12-21T14:00"), ticket.getResponseDeadline());
        assertEquals(at("2026-12-24T10:00"), ticket.getResolutionDeadline());
    }

    @Test
    void lowPriorityAllowsOneWorkingDayAndFiveWorkingDays() {
        Ticket ticket = TicketFixtures.newTicket();

        ticket.setPriority(Priority.LOW, manager, TicketFixtures.clockAt("2026-12-21T10:00"));

        assertEquals(at("2026-12-22T10:00"), ticket.getResponseDeadline());
        assertEquals(at("2026-12-28T10:00"), ticket.getResolutionDeadline());
    }

    @Test
    void ticketWithoutPriorityHasNoDeadlines() {
        Ticket ticket = TicketFixtures.newTicket();

        assertNull(ticket.getResponseDeadline());
        assertNull(ticket.getResolutionDeadline());
    }

    @Test
    void rejectedPriorityChangeStoresNoDeadline() {
        Ticket ticket = TicketFixtures.newTicket();

        assertThrows(UnauthorizedActionException.class, () -> ticket.setPriority(Priority.HIGH,
                TicketFixtures.REQUESTER, TicketFixtures.clockAt("2026-12-21T10:00")));

        assertNull(ticket.getResponseDeadline());
        assertNull(ticket.getResolutionDeadline());
    }

    @Test
    void changingThePriorityCalculatesBothDeadlinesFromTheNewMoment() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.setPriority(Priority.LOW, manager, TicketFixtures.clockAt("2026-12-21T10:00"));

        ticket.setPriority(Priority.HIGH, manager, TicketFixtures.clockAt("2026-12-22T15:00"));

        assertEquals(at("2026-12-22T16:00"), ticket.getResponseDeadline());
        assertEquals(at("2026-12-23T15:00"), ticket.getResolutionDeadline());
    }
}
