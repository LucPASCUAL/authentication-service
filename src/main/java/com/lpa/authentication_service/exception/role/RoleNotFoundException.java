package com.lpa.authentication_service.exception.role;

public class RoleNotFoundException extends Exception {

    public RoleNotFoundException(Long id) {
        super("role with id " + id + " hasn't been found");
    }

    public RoleNotFoundException(String name) {
        super("role with name \"" + name + "\" hasn't been found");
    }
}
