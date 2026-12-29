package edu.cbu.team11.helpdesk.application;

import edu.cbu.team11.helpdesk.domain.Category;
import edu.cbu.team11.helpdesk.domain.Dashboard;
import edu.cbu.team11.helpdesk.domain.InvalidAssigneeException;
import edu.cbu.team11.helpdesk.domain.MissingFieldsException;
import edu.cbu.team11.helpdesk.domain.Priority;
import edu.cbu.team11.helpdesk.domain.Role;
import edu.cbu.team11.helpdesk.domain.StatusChange;
import edu.cbu.team11.helpdesk.domain.Ticket;
import edu.cbu.team11.helpdesk.domain.User;
import edu.cbu.team11.helpdesk.persistence.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Locale;

/**
 * Use cases of the help desk. Finds the acting user, lets the domain class apply the business rules
 * and stores the result. Contains no business rule itself.
 */
@Service
public class TicketService {

    private final TicketRepository repository;
    private final UserDirectory users;
    private final Clock clock;

    public TicketService(TicketRepository repository, UserDirectory users, Clock clock) {
        this.repository = repository;
        this.users = users;
        this.clock = clock;
    }

    // US-10 / SR-13 (HD-15): called by AutoCloseJob; the rule is in Ticket.autoClose. Returns how many were closed.
    @Transactional
    public int autoCloseResolvedTickets() {
        List<Ticket> closed = repository.findAllByOrderByIdAsc().stream()
                .filter(ticket -> ticket.autoClose(clock))
                .toList();
        repository.saveAll(closed);
        return closed.size();
    }

    // US-12 / SR-15 (HD-14): the counts are calculated by Dashboard; only the manager may see them.
    @Transactional(readOnly = true)
    public Dashboard dashboard(String userName) {
        User viewer = users.require(userName);
        return Dashboard.of(viewer, repository.findAllByOrderByIdAsc(), clock);
    }

    @Transactional
    public Ticket create(String userName, String title, String category, String description, String location) {
        User requester = users.require(userName);
        Ticket ticket = Ticket.create(requester, title, parseCategory(category), description, location, clock);
        return repository.save(ticket);
    }

    @Transactional(readOnly = true)
    public Ticket get(String userName, Long id) {
        User viewer = users.require(userName);
        Ticket ticket = find(id);
        ticket.requireVisibleTo(viewer);
        return ticket;
    }

    // US-02 / SR-14: a requester gets only their own tickets; technicians and the manager get all of them.
    // US-14 / SR-16 (HD-17): visible to the same users as the ticket. The history is read inside the transaction,
    // because it is loaded lazily and spring.jpa.open-in-view is off.
    @Transactional(readOnly = true)
    public List<StatusChange> history(String userName, Long id) {
        User viewer = users.require(userName);
        Ticket ticket = find(id);
        ticket.requireVisibleTo(viewer);
        return ticket.getHistory();
    }

    @Transactional(readOnly = true)
    public List<Ticket> list(String userName) {
        User viewer = users.require(userName);
        if (viewer.role() == Role.REQUESTER) {
            return repository.findByOwnerNameOrderByIdAsc(viewer.name());
        }
        return repository.findAllByOrderByIdAsc();
    }

    @Transactional
    public Ticket setPriority(String userName, Long id, String priority) {
        User actor = users.require(userName);
        Ticket ticket = find(id);
        ticket.setPriority(parsePriority(priority), actor, clock);
        return repository.save(ticket);
    }

    @Transactional
    public Ticket assign(String userName, Long id, String technicianName) {
        User actor = users.require(userName);
        Ticket ticket = find(id);
        if (technicianName == null || technicianName.isBlank()) {
            throw new MissingFieldsException(List.of("technician"));
        }
        User technician = users.find(technicianName).orElseThrow(InvalidAssigneeException::new);
        ticket.assign(technician, actor, clock);
        return repository.save(ticket);
    }

    @Transactional
    public Ticket startWork(String userName, Long id) {
        User actor = users.require(userName);
        Ticket ticket = find(id);
        ticket.startWork(actor, clock);
        return repository.save(ticket);
    }

    @Transactional
    public Ticket resolve(String userName, Long id, String note) {
        User actor = users.require(userName);
        Ticket ticket = find(id);
        ticket.resolve(note, actor, clock);
        return repository.save(ticket);
    }

    @Transactional
    public Ticket cancel(String userName, Long id) {
        User actor = users.require(userName);
        Ticket ticket = find(id);
        ticket.cancel(actor, clock);
        return repository.save(ticket);
    }

    // HD-17: confirm now adds to the lazily loaded history, so it must run in a transaction like the others.
    @Transactional
    public Ticket confirm(String userName, Long id) {
        User actor = users.require(userName);
        Ticket ticket = find(id);
        ticket.confirm(actor, clock);
        return repository.save(ticket);
    }

    @Transactional
    public Ticket reopen(String userName, Long id) {
        User actor = users.require(userName);
        Ticket ticket = find(id);
        ticket.reopen(actor, clock);
        return repository.save(ticket);
    }

    private Ticket find(Long id) {
        return repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }

    // An empty category is left to Ticket.create, which reports it as a missing field.
    private static Category parseCategory(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Category.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new UnknownCategoryException(value);
        }
    }

    private static Priority parsePriority(String value) {
        if (value == null || value.isBlank()) {
            throw new MissingFieldsException(List.of("priority"));
        }
        try {
            return Priority.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new UnknownPriorityException(value);
        }
    }
}
