package edu.cbu.team11.helpdesk.application;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** HD-15 / SR-13 (US-10): the auto-close job. Runs at the start of every hour. */
@Component
public class AutoCloseJob {

    private final TicketService service;

    public AutoCloseJob(TicketService service) {
        this.service = service;
    }

    @Scheduled(cron = "0 0 * * * *", zone = "Europe/Istanbul")
    public void run() {
        service.autoCloseResolvedTickets();
    }

    /** Turns on @Scheduled for the application. */
    @Configuration(proxyBeanMethods = false)
    @EnableScheduling
    static class SchedulingConfiguration {
    }
}
