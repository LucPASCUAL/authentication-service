package com.lpa.authentication_service.exception.privilege;

public class PrivilegeNotFoundException extends Exception{

    public PrivilegeNotFoundException(Long id) {
        super("privilege with id " + id + " hasn't been found");
    }

    public PrivilegeNotFoundException(String name) {
        super("privilege with name \"" + name + "\" hasn't been found");
    }
}
