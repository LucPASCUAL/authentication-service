package com.lpa.authentication_service.exception;

public class UsernameAlreadyExistsException extends Exception{

    public UsernameAlreadyExistsException(String username) {
        super("registration has failed");
    }
}
