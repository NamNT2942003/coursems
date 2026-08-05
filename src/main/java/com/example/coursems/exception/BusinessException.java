package com.example.coursems.exception;

public class BusinessException extends RuntimeException {
    private String field;

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}