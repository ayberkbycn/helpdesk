package edu.cbu.team11.helpdesk.domain;

import java.time.Duration;
import java.time.Instant;

/**
 * Working time of the IT unit: Monday to Friday, 08:30 to 17:30, Europe/Istanbul (SR-11, FS-2).
 * Public holidays are not considered (SRS assumption A3).
 */
public final class WorkingHours {

    private WorkingHours() {
    }

    /** Returns the moment at which the given amount of working time has passed since {@code from}. */
    public static Instant add(Instant from, Duration workingTime) {
        return from.plus(workingTime);
    }
}
