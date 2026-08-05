package com.example.coursems.exception;

import com.example.coursems.dto.response.FieldError;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ValidationException extends RuntimeException {
    private final List<FieldError> errors;

    public ValidationException(String field, String message) {
        super("Dữ liệu không hợp lệ");
        this.errors = new ArrayList<>();
        this.errors.add(new FieldError(field, message));
    }

    public ValidationException(List<FieldError> errors) {
        super("Dữ liệu không hợp lệ");
        this.errors = errors;
    }

    public ValidationException(String message, List<FieldError> errors) {
        super(message);
        this.errors = errors;
    }
}
