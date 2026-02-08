package edu.fra.uas.grade_calculation.handler;

import edu.fra.uas.grade_calculation.ApiError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, WebRequest request) {

        String path = extractPath(request);
        String traceId = getTraceId();

        List<ApiError.FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> {
                    ApiError.FieldError fe = new ApiError.FieldError();
                    fe.setField(error.getField());
                    fe.setRejectedValue(String.valueOf(error.getRejectedValue()));
                    fe.setMessage(error.getDefaultMessage());
                    return fe;
                })
                .collect(Collectors.toList());

        ApiError error = new ApiError();
        error.setTimestamp(LocalDateTime.now());
        error.setStatus(HttpStatus.BAD_REQUEST.value());
        error.setError("Validation Error");
        error.setMessage("One or more validation errors occurred");
        error.setPath(path);
        error.setTraceId(traceId);
        error.setFieldErrors(fieldErrors);

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException ex, WebRequest request) {

        String path = extractPath(request);
        String traceId = getTraceId();

        List<ApiError.FieldError> fieldErrors = new ArrayList<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            ApiError.FieldError fe = new ApiError.FieldError();
            fe.setField(violation.getPropertyPath().toString());
            fe.setRejectedValue(String.valueOf(violation.getInvalidValue()));
            fe.setMessage(violation.getMessage());
            fieldErrors.add(fe);
        }

        ApiError error = new ApiError();
        error.setTimestamp(LocalDateTime.now());
        error.setStatus(HttpStatus.BAD_REQUEST.value());
        error.setError("Constraint Violation");
        error.setMessage("One or more validation constraints were violated");
        error.setPath(path);
        error.setTraceId(traceId);
        error.setFieldErrors(fieldErrors);

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(Exception ex, WebRequest request) {

        String path = extractPath(request);
        String traceId = getTraceId();

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String error = "Internal Server Error";

        if (ex.getMessage() != null && ex.getMessage().contains("not found")) {
            status = HttpStatus.NOT_FOUND;
            error = "Not Found";
        }

        ApiError apiError = new ApiError();
        apiError.setTimestamp(LocalDateTime.now());
        apiError.setStatus(status.value());
        apiError.setError(error);
        apiError.setMessage(ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred");
        apiError.setPath(path);
        apiError.setTraceId(traceId);

        return ResponseEntity.status(status).body(apiError);
    }

    private String extractPath(WebRequest request) {
        if (request instanceof ServletWebRequest servletWebRequest) {
            return servletWebRequest.getRequest().getRequestURI();
        }
        return "";
    }

    private String getTraceId() {
        return Optional.ofNullable(MDC.get("traceId")).orElse("");
    }
}
