package edu.fra.uas.tenant_service.handler;

import edu.fra.uas.tenant_service.model.dto.ApiError;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, WebRequest request) {
        String path = extractPath(request);

        List<ApiError.FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> ApiError.FieldError.builder()
                        .field(err.getField())
                        .rejectedValue(String.valueOf(err.getRejectedValue()))
                        .message(err.getDefaultMessage())
                        .build())
                .toList();

        ApiError apiError = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation Error")
                .message("One or more validation errors occurred")
                .path(path)
                .fieldErrors(fieldErrors)
                .build();

        log.warn("Validation failed: {} field errors | path={}", fieldErrors.size(), path);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
        String path = extractPath(request);

        List<ApiError.FieldError> fieldErrors = new ArrayList<>();
        for (ConstraintViolation<?> v : ex.getConstraintViolations()) {
            fieldErrors.add(ApiError.FieldError.builder()
                    .field(v.getPropertyPath().toString())
                    .rejectedValue(String.valueOf(v.getInvalidValue()))
                    .message(v.getMessage())
                    .build());
        }

        ApiError apiError = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Constraint Violation")
                .message("One or more validation constraints were violated")
                .path(path)
                .fieldErrors(fieldErrors)
                .build();

        log.warn("Constraint violation: {} violations | path={}", fieldErrors.size(), path);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        String path = extractPath(request);

        ApiError apiError = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Bad Request")
                .message(ex.getMessage() != null ? ex.getMessage() : "Invalid request")
                .path(path)
                .build();

        log.warn("Bad request: {} | path={}", ex.getMessage(), path);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, WebRequest request) {
        String path = extractPath(request);

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String err = "Internal Server Error";

        String msg = ex.getMessage();
        if (msg != null && msg.toLowerCase().contains("not found")) {
            status = HttpStatus.NOT_FOUND;
            err = "Not Found";
        }

        ApiError apiError = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(err)
                .message(msg != null ? msg : "An unexpected error occurred")
                .path(path)
                .build();

        log.error("Unhandled exception | path={} | status={} | type={}", path, status.value(), ex.getClass().getSimpleName(), ex);
        return ResponseEntity.status(status).body(apiError);
    }

    private String extractPath(WebRequest request) {
        if (request instanceof ServletWebRequest r) {
            return r.getRequest().getRequestURI();
        }
        return "";
    }
}



