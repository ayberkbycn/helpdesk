package edu.cbu.team11.helpdesk.application;

public class UnknownUserException extends RuntimeException {

    public UnknownUserException() {
        super("The X-User header is missing or does not name a known user");
    }
}
