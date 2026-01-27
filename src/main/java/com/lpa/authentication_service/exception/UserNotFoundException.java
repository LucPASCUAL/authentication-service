package com.lpa.authentication_service.exception;

public class UserNotFoundException extends Exception{

    public UserNotFoundException(Long id) {
        super("User not found with id " + id);
    }
}
