package com.kood.match_me.exception;

public class FieldMissingException extends RuntimeException {
    public FieldMissingException(String field) {
        super(field);
    }
    public FieldMissingException() {
        super();
    }
}
