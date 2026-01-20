package com.lpa.authentication_service.exception;

public class ResponseBodyIsEmptyException extends Exception{

    public ResponseBodyIsEmptyException() {
        super("Response body cannot be empty");
    }
}
