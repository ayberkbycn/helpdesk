package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketAssignmentTest {

    private final User manager = new User("Manager", Role.MANAGER);
    private final User technician = new User("Tech", Role.TECHNICIAN);
    private final User otherTechnician = new User("Other Tech", Role.TECHNICIAN);

    private Ticket validTicket() {
        return TicketFixtures.newTicket();
    }

    @Test
    void managerAssignsNewTicketToActiveTechnician() {
        Ticket ticket = validTicket();

        ticket.assign(technician, manager);

        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertEquals(technician, ticket.getAssignee());
    }

    @Test
    void technicianCannotAssignTicket() {
        Ticket ticket = validTicket();

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.assign(technician, technician));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    @Test
    void requesterCannotAssignTicket() {
        Ticket ticket = validTicket();
        User requester = new User("Requester", Role.REQUESTER);

        assertThrows(UnauthorizedActionException.class,
                () -> ticket.assign(technician, requester));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    @Test
    void inactiveTechnicianCannotBeAssigned() {
        Ticket ticket = validTicket();
        User inactiveTechnician = new User("Former Tech", Role.TECHNICIAN, false);

        assertThrows(InvalidAssigneeException.class,
                () -> ticket.assign(inactiveTechnician, manager));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    @Test
    void userWhoIsNotTechnicianCannotBeAssigned() {
        Ticket ticket = validTicket();
        User requester = new User("Requester", Role.REQUESTER);

        assertThrows(InvalidAssigneeException.class,
                () -> ticket.assign(requester, manager));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    // CHG-02 replaces ticketThatIsNotNewCannotBeAssignedAgain: an open ticket can now be reassigned.
    @Test
    void managerReassignsAssignedTicketToAnotherTechnician() {
        Ticket ticket = validTicket();
        ticket.assign(technician, manager);

        ticket.assign(otherTechnician, manager);

        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertEquals(otherTechnician, ticket.getAssignee());
    }

    @Test
    void managerReassignsInProgressTicketAndItBecomesAssigned() {
        Ticket ticket = validTicket();
        ticket.assign(technician, manager);
        ticket.startWork(technician);

        ticket.assign(otherTechnician, manager);

        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertEquals(otherTechnician, ticket.getAssignee());
    }

    @Test
    void managerReassignsReopenedTicketAndItBecomesAssigned() {
        Ticket ticket = validTicket();
        ticket.assign(technician, manager);
        ticket.startWork(technician);
        ticket.resolve("Restarted the router", technician, TicketFixtures.CLOCK);
        ticket.reopen(TicketFixtures.REQUESTER);

        ticket.assign(otherTechnician, manager);

        assertEquals(TicketStatus.ASSIGNED, ticket.getStatus());
        assertEquals(otherTechnician, ticket.getAssignee());
    }

    @Test
    void ticketCannotBeReassignedToItsCurrentTechnician() {
        Ticket ticket = validTicket();
        ticket.assign(technician, manager);
        ticket.startWork(technician);

        assertThrows(InvalidAssigneeException.class,
                () -> ticket.assign(technician, manager));
        assertEquals(TicketStatus.IN_PROGRESS, ticket.getStatus());
        assertEquals(technician, ticket.getAssignee());
    }

    @Test
    void closedTicketCannotBeReassigned() {
        Ticket ticket = validTicket();
        ticket.assign(technician, manager);
        ticket.startWork(technician);
        ticket.resolve("Restarted the router", technician, TicketFixtures.CLOCK);
        ticket.confirm(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.assign(otherTechnician, manager));
        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
        assertEquals(technician, ticket.getAssignee());
    }

    @Test
    void cancelledTicketCannotBeAssigned() {
        Ticket ticket = validTicket();
        ticket.cancel(TicketFixtures.REQUESTER);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.assign(technician, manager));
        assertEquals(TicketStatus.CANCELLED, ticket.getStatus());
        assertNull(ticket.getAssignee());
    }

    @Test
    void reassignmentKeepsTheDeadlines() {
        Ticket ticket = validTicket();
        ticket.setPriority(Priority.HIGH, manager, TicketFixtures.clockAt("2026-12-21T10:00"));
        ticket.assign(technician, manager);
        Instant responseDeadline = ticket.getResponseDeadline();
        Instant resolutionDeadline = ticket.getResolutionDeadline();

        ticket.assign(otherTechnician, manager);

        assertEquals(responseDeadline, ticket.getResponseDeadline());
        assertEquals(resolutionDeadline, ticket.getResolutionDeadline());
    }
}
