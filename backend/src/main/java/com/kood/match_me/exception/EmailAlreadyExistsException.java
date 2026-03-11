package com.kood.match_me.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("Email already exists: " + email);
    }
    public EmailAlreadyExistsException() {
        super("Email already exists");
    }
}
