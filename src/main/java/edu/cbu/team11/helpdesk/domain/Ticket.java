package edu.cbu.team11.helpdesk.domain;

public class Ticket {

    private TicketStatus status = TicketStatus.NEW;

    public TicketStatus getStatus() {
        return status;
    }

    public void changeStatus(TicketStatus target) {
        if (status == TicketStatus.CANCELLED) {
        throw new InvalidStatusTransitionException();
        }
        if (status == TicketStatus.NEW && target == TicketStatus.CLOSED) {
            throw new InvalidStatusTransitionException();
        }
        status = target;
    }
}