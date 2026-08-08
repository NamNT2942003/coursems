package com.example.coursems.advice;

import com.example.coursems.dto.response.ErrorResponse;
import com.example.coursems.dto.response.FieldError;
import com.example.coursems.exception.BusinessException;
import com.example.coursems.exception.DuplicateResourceException;
import com.example.coursems.exception.ResourceNotFoundException;
import com.example.coursems.exception.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.security.access.AccessDeniedException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        List<FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> new FieldError(err.getField(), err.getDefaultMessage()))
                .collect(Collectors.toList());

        ErrorResponse response = ErrorResponse.of("Dữ liệu không hợp lệ", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> handleCustomValidationException(ValidationException ex) {
        ErrorResponse response = ErrorResponse.of(ex.getMessage(), ex.getErrors());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String paramName = ex.getName();
        Class<?> requiredType = ex.getRequiredType();
        String providedValue = ex.getValue() != null ? ex.getValue().toString() : "null";

        String errorMessage;
        if (requiredType != null && requiredType.isEnum()) {
            String validValues = Arrays.stream(requiredType.getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            errorMessage = String.format("Giá trị '%s' không hợp lệ cho tham số '%s'. Chỉ chấp nhận các giá trị: %s",
                    providedValue, paramName, validValues);
        } else {
            String typeName = requiredType != null ? requiredType.getSimpleName() : "unknown";
            errorMessage = String.format("Giá trị '%s' không hợp lệ. Tham số '%s' phải là kiểu %s",
                    providedValue, paramName, typeName);
        }

        List<FieldError> errors = new ArrayList<>();
        errors.add(new FieldError(paramName, errorMessage));

        ErrorResponse response = ErrorResponse.of("Dữ liệu không hợp lệ", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        ErrorResponse response = ErrorResponse.of("Tên đăng nhập hoặc mật khẩu không đúng");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handleDisabledException(DisabledException ex) {
        ErrorResponse response = ErrorResponse.of("Tài khoản đã bị vô hiệu hóa");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        List<FieldError> errors = new ArrayList<>();
        String fieldName = null;
        String message = "Dữ liệu gửi lên không đúng định dạng";

        Throwable cause = ex.getCause();
        // Duyệt cause chain để tìm MismatchedInputException (bao gồm cả InvalidFormatException)
        while (cause != null && !(cause instanceof MismatchedInputException)) {
            cause = cause.getCause();
        }

        if (cause instanceof MismatchedInputException mismatchedEx) {
            if (mismatchedEx.getPath() != null && !mismatchedEx.getPath().isEmpty()) {
                fieldName = mismatchedEx.getPath().get(0).getPropertyName();
            }

            Class<?> targetType = mismatchedEx.getTargetType();

            if (cause instanceof InvalidFormatException invalidFormatException) {
                // InvalidFormatException có thêm getValue() chứa giá trị lỗi
                Object value = invalidFormatException.getValue();
                String rawValue = value != null ? value.toString() : "";

                if (targetType != null && Number.class.isAssignableFrom(targetType)) {
                    message = rawValue.isBlank()
                            ? String.format("Trường '%s' không được để trống", fieldName)
                            : String.format("Trường '%s' phải là một số hợp lệ (giá trị '%s' không hợp lệ)", fieldName, rawValue);
                } else if (targetType != null && targetType.isEnum()) {
                    String validValues = Arrays.stream(targetType.getEnumConstants())
                            .map(Object::toString)
                            .collect(Collectors.joining(", "));
                    message = String.format(
                            "Trường '%s' có giá trị '%s' không hợp lệ. Chỉ chấp nhận: %s",
                            fieldName, rawValue, validValues);
                } else {
                    message = String.format("Trường '%s' có giá trị '%s' không đúng định dạng", fieldName, rawValue);
                }
            } else {
                // MismatchedInputException thuần (vd: coerce String → Number)
                // Lấy raw value từ message của exception
                String rawValue = extractValueFromMessage(ex.getMessage());
                if (targetType != null && Number.class.isAssignableFrom(targetType)) {
                    message = rawValue != null
                            ? String.format("Trường '%s' phải là một số hợp lệ (giá trị '%s' không hợp lệ)", fieldName, rawValue)
                            : String.format("Trường '%s' phải là một số hợp lệ", fieldName);
                } else {
                    message = String.format("Trường '%s' không đúng định dạng", fieldName);
                }
            }
        }

        errors.add(new FieldError(fieldName, message));
        ErrorResponse response = ErrorResponse.of("Dữ liệu không hợp lệ", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        List<FieldError> errors = new ArrayList<>();
        errors.add(new FieldError(null, "JSON parse error"));
        ErrorResponse response = ErrorResponse.of("Dữ liệu không hợp lệ", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(DuplicateResourceException ex) {
        ErrorResponse response = ErrorResponse.of(ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        ErrorResponse response = ErrorResponse.of(ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex) {
        ErrorResponse response = ErrorResponse.of(ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException ex) {

        String message = (ex.getMessage() != null && !ex.getMessage().isBlank() && !"Access is denied".equalsIgnoreCase(ex.getMessage()))
                ? ex.getMessage()
                : "Truy cập bị từ chối: Bạn không có quyền thực hiện thao tác này";
        ErrorResponse response = ErrorResponse.of(message);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex) {
        ErrorResponse response;
        if (ex.getField() != null) {
            List<FieldError> errors = new ArrayList<>();
            errors.add(new FieldError(ex.getField(), ex.getMessage()));
            response = ErrorResponse.of(ex.getMessage(), errors);
        } else {
            response = ErrorResponse.of(ex.getMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }


    private String extractValueFromMessage(String message) {
        if (message == null) return null;
        int start = message.indexOf("(\"");
        int end = message.indexOf("\")", start);
        if (start != -1 && end != -1) {
            return message.substring(start + 2, end);
        }
        return null;
    }
}
