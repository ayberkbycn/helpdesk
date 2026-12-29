package edu.cbu.team11.helpdesk.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketStatusTransitionTest {

    @Test
    void newTicketCannotBeClosedDirectly() {
        Ticket ticket = new Ticket();

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeStatus(TicketStatus.CLOSED, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.NEW, ticket.getStatus());
    }

    @Test
    void cancelledTicketCannotChangeStatus() {
        Ticket ticket = new Ticket();
        ticket.changeStatus(TicketStatus.CANCELLED, TicketFixtures.CLOCK);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeStatus(TicketStatus.ASSIGNED, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.CANCELLED, ticket.getStatus());
    }

    @Test
    void closedTicketCannotChangeStatus() {
        User manager = new User("Manager", Role.MANAGER);
        User technician = new User("Tech", Role.TECHNICIAN);
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);
        ticket.resolve("Replaced the projector lamp", technician, TicketFixtures.CLOCK);
        ticket.changeStatus(TicketStatus.CLOSED, TicketFixtures.CLOCK);

        assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeStatus(TicketStatus.REOPENED, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }

    @Test
    void rejectedTransitionNamesCurrentAndRequestedStatus() {
        Ticket ticket = TicketFixtures.newTicket();

        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeStatus(TicketStatus.CLOSED, TicketFixtures.CLOCK));

        assertEquals("Cannot change status from NEW to CLOSED", exception.getMessage());
    }

    @Test
    void rejectedChangeOfFinalTicketNamesBothStatuses() {
        Ticket ticket = TicketFixtures.newTicket();
        ticket.changeStatus(TicketStatus.CANCELLED, TicketFixtures.CLOCK);

        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.changeStatus(TicketStatus.ASSIGNED, TicketFixtures.CLOCK));

        assertEquals("Cannot change status from CANCELLED to ASSIGNED", exception.getMessage());
    }

    // CHG-02: an Assigned ticket can be reassigned now, so the rejected assignment uses a Resolved ticket.
    @Test
    void rejectedAssignNamesBothStatuses() {
        User manager = new User("Manager", Role.MANAGER);
        User technician = new User("Tech", Role.TECHNICIAN);
        User otherTechnician = new User("Other Tech", Role.TECHNICIAN);
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);
        ticket.resolve("Replaced the cable", technician, TicketFixtures.CLOCK);

        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.assign(otherTechnician, manager, TicketFixtures.CLOCK));

        assertEquals("Cannot change status from RESOLVED to ASSIGNED", exception.getMessage());
    }

    @Test
    void rejectedStartWorkNamesBothStatuses() {
        User technician = new User("Tech", Role.TECHNICIAN);
        Ticket ticket = TicketFixtures.newTicket();

        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.startWork(technician, TicketFixtures.CLOCK));

        assertEquals("Cannot change status from NEW to IN_PROGRESS", exception.getMessage());
    }

    @Test
    void rejectedResolveNamesBothStatuses() {
        User manager = new User("Manager", Role.MANAGER);
        User technician = new User("Tech", Role.TECHNICIAN);
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);

        InvalidStatusTransitionException exception = assertThrows(InvalidStatusTransitionException.class,
                () -> ticket.resolve("Fixed", technician, TicketFixtures.CLOCK));

        assertEquals("Cannot change status from ASSIGNED to RESOLVED", exception.getMessage());
    }

    @Test
    void managerClosesReopenedTicket() {
        User manager = new User("Manager", Role.MANAGER);
        User technician = new User("Tech", Role.TECHNICIAN);
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);
        ticket.resolve("Replaced the lamp", technician, TicketFixtures.CLOCK);
        ticket.reopen(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);

        ticket.confirm(manager, TicketFixtures.CLOCK);

        assertEquals(TicketStatus.CLOSED, ticket.getStatus());
    }

    @Test
    void ownerCannotCloseReopenedTicket() {
        User manager = new User("Manager", Role.MANAGER);
        User technician = new User("Tech", Role.TECHNICIAN);
        Ticket ticket = TicketFixtures.newTicket();
        ticket.assign(technician, manager, TicketFixtures.CLOCK);
        ticket.startWork(technician, TicketFixtures.CLOCK);
        ticket.resolve("Replaced the lamp", technician, TicketFixtures.CLOCK);
        ticket.reopen(TicketFixtures.REQUESTER, TicketFixtures.CLOCK);

        assertThrows(UnauthorizedActionException.class, () -> ticket.confirm(TicketFixtures.REQUESTER, TicketFixtures.CLOCK));
        assertEquals(TicketStatus.REOPENED, ticket.getStatus());
    }
}
