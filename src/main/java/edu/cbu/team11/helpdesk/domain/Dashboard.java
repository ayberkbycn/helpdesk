package edu.cbu.team11.helpdesk.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * HD-14 / SR-15 (US-12): the manager's dashboard. Calculated from the tickets and the clock at the time of the
 * request; nothing of it is stored.
 *
 * @param openTicketsPerTechnician number of Assigned, In Progress and Reopened tickets per technician name
 * @param overdueTickets           number of overdue tickets (SR-12)
 * @param escalatedTickets         number of escalated tickets (SR-17, CHG-01)
 * @param closedInLast7Days        number of tickets closed in the 7 days before the request
 */
public record Dashboard(Map<String, Long> openTicketsPerTechnician, long overdueTickets, long escalatedTickets,
        long closedInLast7Days) {

    /** US-12 criterion 3: only the manager can open the dashboard. */
    public static Dashboard of(User viewer, List<Ticket> tickets, Clock clock) {
        if (viewer == null || viewer.role() != Role.MANAGER) {
            throw new UnauthorizedActionException();
        }
        return of(tickets, clock);
    }

    public static Dashboard of(List<Ticket> tickets, Clock clock) {
        Map<String, Long> openPerTechnician = tickets.stream()
                .filter(Dashboard::isOpen)
                .collect(Collectors.groupingBy(ticket -> ticket.getAssignee().name(), TreeMap::new,
                        Collectors.counting()));
        long overdue = tickets.stream().filter(ticket -> ticket.isOverdue(clock)).count();
        long escalated = tickets.stream().filter(ticket -> ticket.isEscalated(clock)).count();
        Instant now = clock.instant();
        Instant weekAgo = now.minus(Duration.ofDays(7));
        long closedInLast7Days = tickets.stream()
                .map(Ticket::getClosedAt)
                .filter(closedAt -> closedAt != null && closedAt.isAfter(weekAgo) && !closedAt.isAfter(now))
                .count();
        return new Dashboard(openPerTechnician, overdue, escalated, closedInLast7Days);
    }

    private static boolean isOpen(Ticket ticket) {
        TicketStatus status = ticket.getStatus();
        return status == TicketStatus.ASSIGNED || status == TicketStatus.IN_PROGRESS || status == TicketStatus.REOPENED;
    }
}
