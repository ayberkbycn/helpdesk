package edu.cbu.team11.helpdesk.domain;

import java.time.Duration;

public enum Priority {
    HIGH,
    MEDIUM,
    LOW;

    /** Working time allowed until the ticket leaves New (FS-2). */
    public Duration responseTime() {
        return null;
    }

    /** Working time allowed until the ticket reaches Resolved (FS-2). */
    public Duration resolutionTime() {
        return null;
    }
}
