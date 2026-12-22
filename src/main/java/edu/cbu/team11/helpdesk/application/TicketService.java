package edu.cbu.team11.helpdesk.application;

import edu.cbu.team11.helpdesk.domain.Category;
import edu.cbu.team11.helpdesk.domain.Ticket;
import edu.cbu.team11.helpdesk.domain.User;
import edu.cbu.team11.helpdesk.persistence.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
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

    @Transactional
    public Ticket create(String userName, String title, String category, String description, String location) {
        User requester = users.require(userName);
        Ticket ticket = Ticket.create(requester, title, parseCategory(category), description, location, clock);
        return repository.save(ticket);
    }

    @Transactional(readOnly = true)
    public Ticket get(String userName, Long id) {
        users.require(userName);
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
}
