package com.lpa.authentication_service.exception;

public class UsernameAlreadyExistsException extends Exception{

    public UsernameAlreadyExistsException() {
        super("registration has failed");
    }
}
