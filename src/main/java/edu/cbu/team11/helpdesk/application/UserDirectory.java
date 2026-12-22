package edu.cbu.team11.helpdesk.application;

import edu.cbu.team11.helpdesk.domain.Role;
import edu.cbu.team11.helpdesk.domain.User;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Fixed synthetic users. Authentication is simulated (SRS, section "Users and roles"):
 * the caller names one of these users in the X-User header.
 */
@Component
public class UserDirectory {

    private static final Map<String, User> USERS = Map.of(
            "manager1", new User("manager1", Role.MANAGER),
            "tech1", new User("tech1", Role.TECHNICIAN),
            "tech2", new User("tech2", Role.TECHNICIAN),
            "tech3", new User("tech3", Role.TECHNICIAN, false),
            "requester1", new User("requester1", Role.REQUESTER),
            "requester2", new User("requester2", Role.REQUESTER),
            "requester3", new User("requester3", Role.REQUESTER));

    public User require(String name) {
        User user = name == null ? null : USERS.get(name);
        if (user == null) {
            throw new UnknownUserException();
        }
        return user;
    }
}
