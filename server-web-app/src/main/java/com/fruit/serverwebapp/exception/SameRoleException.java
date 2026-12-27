package com.fruit.serverwebapp.exception;

public class SameRoleException extends RuntimeException {
    public SameRoleException(String message) {
        super(message);
    }
}
