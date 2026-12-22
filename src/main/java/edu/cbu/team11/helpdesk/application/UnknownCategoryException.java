package edu.cbu.team11.helpdesk.application;

import edu.cbu.team11.helpdesk.domain.Category;

import java.util.Arrays;

public class UnknownCategoryException extends RuntimeException {

    public UnknownCategoryException(String value) {
        super("Unknown category: " + value + ". Allowed values: " + Arrays.toString(Category.values()));
    }
}
