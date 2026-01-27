package com.lpa.authentication_service.exception.privilege;

import java.util.Set;

public class PrivilegeNotFoundException extends Exception{

    public PrivilegeNotFoundException(Long id) {
        super("privilege with id " + id + " hasn't been found");
    }

    public PrivilegeNotFoundException(String name) {
        super("privilege with name \"" + name + "\" hasn't been found");
    }

    public PrivilegeNotFoundException(Set<String> names) {
        super("privileges with names \"" + String.join(", ", names) + "\" haven't been found");
    }
}
