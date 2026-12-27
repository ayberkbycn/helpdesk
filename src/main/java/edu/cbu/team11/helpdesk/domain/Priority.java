package edu.cbu.team11.helpdesk.domain;

import java.time.Duration;

/**
 * Priority of a ticket with the working time it allows (FS-2) and its escalation delay (SR-17).
 * One working day is 9 working hours.
 */
public enum Priority {
    HIGH(Duration.ofHours(1), Duration.ofHours(9), Duration.ofHours(1)),
    MEDIUM(Duration.ofHours(4), Duration.ofHours(27), Duration.ofHours(4)),
    LOW(Duration.ofHours(9), Duration.ofHours(45), Duration.ofHours(9));

    private final Duration responseTime;
    private final Duration resolutionTime;
    private final Duration escalationDelay;

    Priority(Duration responseTime, Duration resolutionTime, Duration escalationDelay) {
        this.responseTime = responseTime;
        this.resolutionTime = resolutionTime;
        this.escalationDelay = escalationDelay;
    }

    /** Working time allowed until the ticket leaves New (FS-2). */
    public Duration responseTime() {
        return responseTime;
    }

    /** Working time allowed until the ticket reaches Resolved (FS-2). */
    public Duration resolutionTime() {
        return resolutionTime;
    }

    /** Working time an overdue ticket may stay overdue before it is escalated (SR-17, CHG-01). */
    public Duration escalationDelay() {
        return escalationDelay;
    }
}
