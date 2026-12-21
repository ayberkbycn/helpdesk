package edu.cbu.team11.helpdesk.domain;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Ticket {

    private TicketStatus status = TicketStatus.NEW;
    private Priority priority;
    private User assignee;
    private String title;
    private Category category;
    private String description;
    private String location;
    private User owner;
    private Instant createdAt;
    private String resolutionNote;
    private Instant resolvedAt;

    public static Ticket create(User requester, String title, Category category,
            String description, String location, Clock clock) {
        List<String> missing = new ArrayList<>();
        if (isMissing(title)) {
            missing.add("title");
        }
        if (category == null) {
            missing.add("category");
        }
        if (isMissing(description)) {
            missing.add("description");
        }
        if (isMissing(location)) {
            missing.add("location");
        }
        if (!missing.isEmpty()) {
            throw new MissingFieldsException(missing);
        }
        Ticket ticket = new Ticket();
        ticket.title = title;
        ticket.category = category;
        ticket.description = description;
        ticket.location = location;
        ticket.owner = requester;
        ticket.createdAt = clock.instant();
        return ticket;
    }

    private static boolean isMissing(String value) {
        return value == null || value.isBlank();
    }

    public String getTitle() {
        return title;
    }

    public Category getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public User getOwner() {
        return owner;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority, User actor) {
        requireManager(actor);
        this.priority = priority;
    }

    public User getAssignee() {
        return assignee;
    }

    public void assign(User technician, User actor) {
        requireManager(actor);
        if (status != TicketStatus.NEW) {
            throw new InvalidStatusTransitionException();
        }
        if (technician.role() != Role.TECHNICIAN || !technician.active()) {
            throw new InvalidAssigneeException();
        }
        this.assignee = technician;
        this.status = TicketStatus.ASSIGNED;
    }

    public void startWork(User actor) {
        if (status != TicketStatus.ASSIGNED) {
            throw new InvalidStatusTransitionException();
        }
        requireAssignee(actor);
        this.status = TicketStatus.IN_PROGRESS;
    }

    public void resolve(String note, User actor, Clock clock) {
        if (status != TicketStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException();
        }
        requireAssignee(actor);
        if (isMissing(note)) {
            throw new MissingFieldsException(List.of("resolutionNote"));
        }
        this.resolutionNote = note;
        this.resolvedAt = clock.instant();
        this.status = TicketStatus.RESOLVED;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    private void requireAssignee(User actor) {
        if (!actor.equals(assignee)) {
            throw new UnauthorizedActionException();
        }
    }

    private static void requireManager(User actor) {
        if (actor.role() != Role.MANAGER) {
            throw new UnauthorizedActionException();
        }
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void changeStatus(TicketStatus target) {
        if (isFinal(status)) {
                        throw new InvalidStatusTransitionException(status, target);
        }
        if (status == TicketStatus.NEW && target == TicketStatus.CLOSED) {
                        throw new InvalidStatusTransitionException(status, target);
        }
        status = target;
    }

    private static boolean isFinal(TicketStatus status) {
        return status == TicketStatus.CLOSED || status == TicketStatus.CANCELLED;
    }
}
