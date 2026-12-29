package edu.cbu.team11.helpdesk.persistence;

import edu.cbu.team11.helpdesk.TestcontainersConfiguration;
import edu.cbu.team11.helpdesk.domain.Category;
import edu.cbu.team11.helpdesk.domain.Priority;
import edu.cbu.team11.helpdesk.domain.Role;
import edu.cbu.team11.helpdesk.domain.StatusChange;
import edu.cbu.team11.helpdesk.domain.Ticket;
import edu.cbu.team11.helpdesk.domain.TicketStatus;
import edu.cbu.team11.helpdesk.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Integration tests: tickets are stored in and read back from a real PostgreSQL database
 * (started by Testcontainers). Skipped when Docker is not available; always run in CI.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
@Testcontainers
class TicketPersistenceTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-22T09:00:00Z"), ZoneOffset.UTC);
    private static final User REQUESTER = new User("Requester", Role.REQUESTER);
    private static final User MANAGER = new User("Manager", Role.MANAGER);
    private static final User TECHNICIAN = new User("Tech", Role.TECHNICIAN);

    @Autowired
    private TicketRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    private static Ticket newTicket() {
        return Ticket.create(REQUESTER, "Projector broken", Category.HARDWARE,
                "Projector does not turn on", "Building B, Room 204", CLOCK);
    }

    @Test
    void savedTicketIsReadBackWithAllFields() {
        Long id = repository.saveAndFlush(newTicket()).getId();
        entityManager.clear();

        Ticket loaded = repository.findById(id).orElseThrow();

        assertEquals("Projector broken", loaded.getTitle());
        assertEquals(Category.HARDWARE, loaded.getCategory());
        assertEquals("Projector does not turn on", loaded.getDescription());
        assertEquals("Building B, Room 204", loaded.getLocation());
        assertEquals(REQUESTER, loaded.getOwner());
        assertEquals(Instant.parse("2026-12-22T09:00:00Z"), loaded.getCreatedAt());
        assertEquals(TicketStatus.NEW, loaded.getStatus());
        assertNull(loaded.getPriority());
        assertNull(loaded.getAssignee());
    }

    @Test
    void assignedTicketKeepsStatusPriorityAndAssignee() {
        Ticket ticket = newTicket();
        ticket.setPriority(Priority.HIGH, MANAGER, CLOCK);
        ticket.assign(TECHNICIAN, MANAGER, CLOCK);
        Long id = repository.saveAndFlush(ticket).getId();
        entityManager.clear();

        Ticket loaded = repository.findById(id).orElseThrow();

        assertEquals(TicketStatus.ASSIGNED, loaded.getStatus());
        assertEquals(Priority.HIGH, loaded.getPriority());
        assertEquals(TECHNICIAN, loaded.getAssignee());
    }

    // HD-12: the two deadline columns of migration V3.
    @Test
    void deadlinesSetWithThePriorityAreReadBack() {
        Ticket ticket = newTicket();
        ticket.setPriority(Priority.HIGH, MANAGER, CLOCK);
        Long id = repository.saveAndFlush(ticket).getId();
        entityManager.clear();

        Ticket loaded = repository.findById(id).orElseThrow();

        assertEquals(Instant.parse("2026-12-22T10:00:00Z"), loaded.getResponseDeadline());
        assertEquals(Instant.parse("2026-12-23T09:00:00Z"), loaded.getResolutionDeadline());
    }

    // SRS scenario S3 / risk R6: two people change the same ticket at the same time.
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void saveBasedOnAnOutdatedCopyIsRejected() {
        Long id = repository.saveAndFlush(newTicket()).getId();
        Ticket firstCopy = repository.findById(id).orElseThrow();
        Ticket secondCopy = repository.findById(id).orElseThrow();

        firstCopy.setPriority(Priority.HIGH, MANAGER, CLOCK);
        repository.saveAndFlush(firstCopy);

        secondCopy.setPriority(Priority.LOW, MANAGER, CLOCK);
        assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> repository.saveAndFlush(secondCopy));

        assertEquals(Priority.HIGH, repository.findById(id).orElseThrow().getPriority());
    }

    // HD-17: the status history (migration V5) is stored and read back in order.
    @Test
    void statusHistoryIsReadBackInOrder() {
        Ticket ticket = newTicket();
        ticket.assign(TECHNICIAN, MANAGER, CLOCK);
        ticket.startWork(TECHNICIAN, CLOCK);
        Long id = repository.saveAndFlush(ticket).getId();
        entityManager.clear();

        Ticket loaded = repository.findById(id).orElseThrow();

        assertEquals(List.of(
                new StatusChange(null, TicketStatus.NEW, "Requester", CLOCK.instant()),
                new StatusChange(TicketStatus.NEW, TicketStatus.ASSIGNED, "Manager", CLOCK.instant()),
                new StatusChange(TicketStatus.ASSIGNED, TicketStatus.IN_PROGRESS, "Tech", CLOCK.instant())),
                loaded.getHistory());
    }
}
