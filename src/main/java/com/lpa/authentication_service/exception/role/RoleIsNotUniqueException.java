package com.lpa.authentication_service.exception.role;

public class RoleIsNotUniqueException extends Exception{

    public RoleIsNotUniqueException(String name) {
        super("role with name \"" + name + "\" already exists in the database");
    }
}
