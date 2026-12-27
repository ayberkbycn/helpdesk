package edu.cbu.team11.helpdesk.domain;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Working time of the IT unit: Monday to Friday, 08:30 to 17:30, Europe/Istanbul (SR-11, FS-2).
 * Public holidays are not considered (SRS assumption A3).
 */
public final class WorkingHours {

    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");
    private static final LocalTime START = LocalTime.of(8, 30);
    private static final LocalTime END = LocalTime.of(17, 30);

    private WorkingHours() {
    }

    /** Returns the moment at which the given amount of working time has passed since {@code from}. */
    public static Instant add(Instant from, Duration workingTime) {
        ZonedDateTime current = firstWorkingMoment(from.atZone(ZONE));
        Duration remaining = workingTime;
        while (true) {
            Duration leftToday = Duration.between(current, current.with(END));
            if (remaining.compareTo(leftToday) <= 0) {
                return current.plus(remaining).toInstant();
            }
            remaining = remaining.minus(leftToday);
            current = nextWorkingDayStart(current);
        }
    }

    private static ZonedDateTime firstWorkingMoment(ZonedDateTime moment) {
        if (isWeekend(moment) || !moment.toLocalTime().isBefore(END)) {
            return nextWorkingDayStart(moment);
        }
        if (moment.toLocalTime().isBefore(START)) {
            return moment.with(START);
        }
        return moment;
    }

    private static ZonedDateTime nextWorkingDayStart(ZonedDateTime moment) {
        ZonedDateTime next = moment.plusDays(1).with(START);
        while (isWeekend(next)) {
            next = next.plusDays(1);
        }
        return next;
    }

    private static boolean isWeekend(ZonedDateTime moment) {
        return moment.getDayOfWeek() == DayOfWeek.SATURDAY || moment.getDayOfWeek() == DayOfWeek.SUNDAY;
    }
}
