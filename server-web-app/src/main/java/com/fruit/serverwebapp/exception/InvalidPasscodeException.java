package com.fruit.serverwebapp.exception;

public class InvalidPasscodeException extends RuntimeException {
    public InvalidPasscodeException(String message) {
        super(message);
    }
}
