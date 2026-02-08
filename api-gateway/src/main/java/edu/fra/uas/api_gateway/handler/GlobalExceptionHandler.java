package edu.fra.uas.api_gateway.handler;

import edu.fra.uas.shared.dto.ApiError;
import lombok.extern.slf4j.Slf4j;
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

/**
 * Global Exception Handler for standardized error responses.
 * Handles validation errors, missing entities, and other standard exceptions
 * and converts them into uniform ApiError responses.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles Bean Validation errors (400).
     * Thrown when @Valid fails.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            WebRequest request) {

        String path = extractPath(request);
        String traceId = getTraceId();

        List<ApiError.FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> ApiError.FieldError.builder()
                        .field(error.getField())
                        .rejectedValue(String.valueOf(error.getRejectedValue()))
                        .message(error.getDefaultMessage())
                        .build())
                .collect(Collectors.toList());

        ApiError error = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation Error")
                .message("One or more validation errors occurred")
                .path(path)
                .traceId(traceId)
                .fieldErrors(fieldErrors)
                .build();

        log.warn("Validation failed: {} field errors | path={} | traceId={}",
                fieldErrors.size(), path, traceId);

        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Behandelt ConstraintViolation Fehler (400).
     * Wird geworfen, wenn @Validated fehlschlägt.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException ex,
            WebRequest request) {

        String path = extractPath(request);
        String traceId = getTraceId();

        List<ApiError.FieldError> fieldErrors = new ArrayList<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            fieldErrors.add(ApiError.FieldError.builder()
                    .field(violation.getPropertyPath().toString())
                    .rejectedValue(String.valueOf(violation.getInvalidValue()))
                    .message(violation.getMessage())
                    .build());
        }

        ApiError error = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Constraint Violation")
                .message("One or more validation constraints were violated")
                .path(path)
                .traceId(traceId)
                .fieldErrors(fieldErrors)
                .build();

        log.warn("Constraint violation: {} violations | path={} | traceId={}",
                fieldErrors.size(), path, traceId);

        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Allgemeiner Exception Handler für unvorhergesehene Fehler (500).
     * Behandelt auch fehlende Entitäten und andere Fehler.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(
            Exception ex,
            WebRequest request) {

        String path = extractPath(request);
        String traceId = getTraceId();

        // Bestimme HTTP-Status basierend auf Exception-Typ oder Message
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String error = "Internal Server Error";

        if (ex.getMessage() != null && ex.getMessage().contains("not found")) {
            status = HttpStatus.NOT_FOUND;
            error = "Not Found";
        }

        ApiError apiError = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(error)
                .message(ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred")
                .path(path)
                .traceId(traceId)
                .build();

        log.error("Exception occurred: {} | path={} | status={} | traceId={}",
                ex.getClass().getSimpleName(), path, status.value(), traceId, ex);

        return ResponseEntity.status(status).body(apiError);
    }

    /**
     * Extrahiert den Request-Path aus dem WebRequest.
     */
    private String extractPath(WebRequest request) {
        // Avoid direct use of HttpServletRequest (which may belong to jakarta.servlet or javax.servlet)
        // and instead use WebRequest.getDescription(false) which contains "uri=/..." for servlet requests.
        String description = request.getDescription(false);
        if (description != null && description.startsWith("uri=")) {
            return description.substring(4);
        }
        return "";
    }

    /**
     * Gibt die TraceId aus dem MDC oder einen leeren String zurück.
     */
    private String getTraceId() {
        return Optional.ofNullable(org.slf4j.MDC.get("traceId")).orElse("");
    }
}
