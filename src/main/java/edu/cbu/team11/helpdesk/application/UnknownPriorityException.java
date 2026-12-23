package edu.cbu.team11.helpdesk.application;

import edu.cbu.team11.helpdesk.domain.Priority;

import java.util.Arrays;

public class UnknownPriorityException extends RuntimeException {

    public UnknownPriorityException(String value) {
        super("Unknown priority: " + value + ". Allowed values: " + Arrays.toString(Priority.values()));
    }
}
