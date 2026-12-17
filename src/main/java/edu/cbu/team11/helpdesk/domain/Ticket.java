package edu.cbu.team11.helpdesk.domain;

public class Ticket {

    private TicketStatus status = TicketStatus.NEW;

    public static Ticket create(String title, Category category, String description, String location) {
        if (title == null || title.isBlank()) {
            throw new MissingFieldsException();
        }
        if (category == null) {
            throw new MissingFieldsException();
        }
        if (description == null || description.isBlank()) {
            throw new MissingFieldsException();
        }
        if (location == null || location.isBlank()) {
            throw new MissingFieldsException();
        }
        return new Ticket();
    }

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