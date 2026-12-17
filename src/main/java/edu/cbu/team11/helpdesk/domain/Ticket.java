package edu.cbu.team11.helpdesk.domain;

public class Ticket {

    private TicketStatus status = TicketStatus.NEW;

    public static Ticket create(String title, Category category, String description, String location) {
        if (isMissing(title) || category == null || isMissing(description) || isMissing(location)) {
            throw new MissingFieldsException();
        }
        return new Ticket();
    }

    private static boolean isMissing(String value) {
        return value == null || value.isBlank();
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