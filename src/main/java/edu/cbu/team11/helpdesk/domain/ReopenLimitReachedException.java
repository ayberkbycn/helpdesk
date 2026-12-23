package edu.cbu.team11.helpdesk.domain;

/** A ticket can be reopened at most twice (SR-09). After that the requester opens a new ticket. */
public class ReopenLimitReachedException extends RuntimeException {

    public ReopenLimitReachedException() {
        super("The ticket has already been reopened twice and cannot be reopened again");
    }
}
