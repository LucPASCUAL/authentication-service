package com.lpa.authentication_service.exception.privilege;

public class PrivilegeAlreadyAssociatedException extends Exception {

    public PrivilegeAlreadyAssociatedException() {
        super("Privilege already associated!");
    }
}
