package edu.cbu.team11.helpdesk.domain;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(TicketStatus current, TicketStatus requested) {
        super("Cannot change status from " + current + " to " + requested);
    }
}