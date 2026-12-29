package edu.cbu.team11.helpdesk.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ticket")
public class Ticket {

    // SR-13: 7 calendar days of 24 hours (Europe/Istanbul has no daylight saving time).
    private static final Duration AUTO_CLOSE_AFTER = Duration.ofDays(7);

    // HD-17: user recorded for changes that no person made (automatic close, generic status change).
    private static final String SYSTEM = "system";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Optimistic locking: a save based on an outdated copy of the ticket is rejected (SRS scenario S3, risk R6).
    @Version
    private Long version;

    @Enumerated(EnumType.STRING)
    private TicketStatus status = TicketStatus.NEW;

    @Enumerated(EnumType.STRING)
    private Priority priority;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "assignee_name")),
            @AttributeOverride(name = "role", column = @Column(name = "assignee_role")),
            @AttributeOverride(name = "active", column = @Column(name = "assignee_active"))
    })
    private User assignee;

    private String title;

    @Enumerated(EnumType.STRING)
    private Category category;

    private String description;
    private String location;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "owner_name")),
            @AttributeOverride(name = "role", column = @Column(name = "owner_role")),
            @AttributeOverride(name = "active", column = @Column(name = "owner_active"))
    })
    private User owner;

    private Instant createdAt;
    private String resolutionNote;
    private Instant resolvedAt;
    private int reopenCount;
    private Instant responseDeadline;
    private Instant resolutionDeadline;
    private Instant closedAt;

    // HD-17 / SR-16: every status change in time order. Loaded only when it is read (see TicketService.history).
    @ElementCollection
    @CollectionTable(name = "ticket_status_change", joinColumns = @JoinColumn(name = "ticket_id"))
    @OrderColumn(name = "position")
    private List<StatusChange> history = new ArrayList<>();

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
        ticket.history.add(new StatusChange(null, TicketStatus.NEW, nameOf(requester), ticket.createdAt));
        return ticket;
    }

    private static boolean isMissing(String value) {
        return value == null || value.isBlank();
    }

    public Long getId() {
        return id;
    }

    public Long getVersion() {
        return version;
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

    public void setPriority(Priority priority, User actor, Clock clock) {
        requireManager(actor);
        if (priority == null) {
            throw new MissingFieldsException(List.of("priority"));
        }
        this.priority = priority;
        Instant now = clock.instant();
        this.responseDeadline = WorkingHours.add(now, priority.responseTime());
        this.resolutionDeadline = WorkingHours.add(now, priority.resolutionTime());
    }

    public Instant getResponseDeadline() {
        return responseDeadline;
    }

    public Instant getResolutionDeadline() {
        return resolutionDeadline;
    }

    /** SR-12: whether the ticket is late at the time of the given clock. */
    public boolean isOverdue(Clock clock) {
        if (responseDeadline == null) {
            return false;
        }
        Instant now = clock.instant();
        if (status == TicketStatus.NEW) {
            return now.isAfter(responseDeadline);
        }
        return isWaitingForResolution() && now.isAfter(resolutionDeadline);
    }

    /** SR-17 (CHG-01): overdue for longer than the escalation delay of the priority. */
    public boolean isEscalated(Clock clock) {
        if (!isOverdue(clock)) {
            return false;
        }
        Instant missedDeadline = status == TicketStatus.NEW ? responseDeadline : resolutionDeadline;
        Instant escalationTime = WorkingHours.add(missedDeadline, priority.escalationDelay());
        return clock.instant().isAfter(escalationTime);
    }

    private boolean isWaitingForResolution() {
        return status == TicketStatus.ASSIGNED || status == TicketStatus.IN_PROGRESS
                || status == TicketStatus.REOPENED;
    }

    public User getAssignee() {
        return assignee;
    }

    public void assign(User technician, User actor, Clock clock) {
        requireManager(actor);
        if (!canBeAssigned(status)) {
            throw new InvalidStatusTransitionException(status, TicketStatus.ASSIGNED);
        }
        if (technician == null || technician.role() != Role.TECHNICIAN || !technician.active()
                || technician.equals(assignee)) {
            throw new InvalidAssigneeException();
        }
        this.assignee = technician;
        changeTo(TicketStatus.ASSIGNED, actor.name(), clock);
    }

    // CHG-02: a New ticket is assigned; an Assigned, In Progress or Reopened ticket can be reassigned.
    private static boolean canBeAssigned(TicketStatus status) {
        return status == TicketStatus.NEW
                || status == TicketStatus.ASSIGNED
                || status == TicketStatus.IN_PROGRESS
                || status == TicketStatus.REOPENED;
    }

    public void startWork(User actor, Clock clock) {
        if (status != TicketStatus.ASSIGNED && status != TicketStatus.REOPENED) {
            throw new InvalidStatusTransitionException(status, TicketStatus.IN_PROGRESS);
        }
        requireAssignee(actor);
        changeTo(TicketStatus.IN_PROGRESS, actor.name(), clock);
    }

    public void resolve(String note, User actor, Clock clock) {
        if (status != TicketStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException(status, TicketStatus.RESOLVED);
        }
        requireAssignee(actor);
        if (isMissing(note)) {
            throw new MissingFieldsException(List.of("resolutionNote"));
        }
        this.resolutionNote = note;
        this.resolvedAt = clock.instant();
        changeTo(TicketStatus.RESOLVED, actor.name(), clock);
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void confirm(User actor, Clock clock) {
        if (status != TicketStatus.RESOLVED && status != TicketStatus.REOPENED) {
            throw new InvalidStatusTransitionException(status, TicketStatus.CLOSED);
        }
        requireActor(actor);
        if (status == TicketStatus.REOPENED && actor.role() != Role.MANAGER) {
            throw new UnauthorizedActionException();
        }
        if (!actor.equals(owner) && actor.role() != Role.MANAGER) {
            throw new UnauthorizedActionException();
        }
        changeTo(TicketStatus.CLOSED, actor.name(), clock);
        this.closedAt = clock.instant();
    }

    /**
     * HD-15 / SR-13 (US-10): closes a Resolved ticket when 7 calendar days have passed since its resolution
     * without requester action. Returns whether the ticket was closed; any other ticket is left unchanged.
     */
    public boolean autoClose(Clock clock) {
        if (status != TicketStatus.RESOLVED || resolvedAt == null) {
            return false;
        }
        Instant now = clock.instant();
        if (now.isBefore(resolvedAt.plus(AUTO_CLOSE_AFTER))) {
            return false;
        }
        changeTo(TicketStatus.CLOSED, SYSTEM, clock);
        this.closedAt = now;
        return true;
    }

    public void reopen(User actor, Clock clock) {
        if (status != TicketStatus.RESOLVED) {
            throw new InvalidStatusTransitionException(status, TicketStatus.REOPENED);
        }
        requireActor(actor);
        if (!actor.equals(owner)) {
            throw new UnauthorizedActionException();
        }
        if (reopenCount >= 2) {
            throw new ReopenLimitReachedException();
        }
        this.reopenCount++;
        changeTo(TicketStatus.REOPENED, actor.name(), clock);
    }

    // HD-14: when the ticket was closed; empty for tickets closed before V4 (no backfill).
    public Instant getClosedAt() {
        return closedAt;
    }

    /** HD-17 / SR-16: the status changes of this ticket, oldest first. */
    public List<StatusChange> getHistory() {
        return List.copyOf(history);
    }

    /** Sets the new status and records the change (SR-16). */
    private void changeTo(TicketStatus target, String changedBy, Clock clock) {
        history.add(new StatusChange(status, target, changedBy, clock.instant()));
        this.status = target;
    }

    private static String nameOf(User user) {
        return user == null ? "unknown" : user.name();
    }

    public int getReopenCount() {
        return reopenCount;
    }

    public void cancel(User actor, Clock clock) {
        if (status != TicketStatus.NEW) {
            throw new InvalidStatusTransitionException(status, TicketStatus.CANCELLED);
        }
        requireActor(actor);
        if (!actor.equals(owner)) {
            throw new UnauthorizedActionException();
        }
        changeTo(TicketStatus.CANCELLED, actor.name(), clock);
    }

    /** A requester may see only their own tickets (US-02, SR-14, NFR-02). */
    public void requireVisibleTo(User viewer) {
        requireActor(viewer);
        if (viewer.role() == Role.REQUESTER && !viewer.equals(owner)) {
            throw new UnauthorizedActionException();
        }
    }

    /** A call without an acting user is rejected like any other unauthorized call (HD-22). */
    private static void requireActor(User actor) {
        if (actor == null) {
            throw new UnauthorizedActionException();
        }
    }

    private void requireAssignee(User actor) {
        requireActor(actor);
        if (!actor.equals(assignee)) {
            throw new UnauthorizedActionException();
        }
    }

    private static void requireManager(User actor) {
        requireActor(actor);
        if (actor.role() != Role.MANAGER) {
            throw new UnauthorizedActionException();
        }
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void changeStatus(TicketStatus target, Clock clock) {
        if (isFinal(status) || (status == TicketStatus.NEW && target == TicketStatus.CLOSED)) {
            throw new InvalidStatusTransitionException(status, target);
        }
        changeTo(target, SYSTEM, clock);
    }

    private static boolean isFinal(TicketStatus status) {
        return status == TicketStatus.CLOSED || status == TicketStatus.CANCELLED;
    }
}
