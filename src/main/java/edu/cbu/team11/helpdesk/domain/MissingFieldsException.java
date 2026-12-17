package edu.cbu.team11.helpdesk.domain;

import java.util.List;

public class MissingFieldsException extends RuntimeException {

    private final List<String> missingFields;

    public MissingFieldsException(List<String> missingFields) {
        super("Missing mandatory fields: " + String.join(", ", missingFields));
        this.missingFields = List.copyOf(missingFields);
    }

    public List<String> getMissingFields() {
        return missingFields;
    }
}