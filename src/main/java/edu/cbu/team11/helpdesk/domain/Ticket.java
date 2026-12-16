package edu.cbu.team11.helpdesk.domain;

public class Ticket {

    private TicketStatus status = TicketStatus.NEW;

    public TicketStatus getStatus() {
        return status;
    }

    public void changeStatus(TicketStatus target) {
        // behaviour intentionally missing (TDD: added after the RED test)
    }
}
