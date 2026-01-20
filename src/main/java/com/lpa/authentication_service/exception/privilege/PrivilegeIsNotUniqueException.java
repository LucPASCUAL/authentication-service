package com.lpa.authentication_service.exception.privilege;

public class PrivilegeIsNotUniqueException extends Exception{

    public PrivilegeIsNotUniqueException(String name) {
        super("privilege with name \"" + name + "\" already exists in the database");
    }
}
