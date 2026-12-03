/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jakarta.servlet.http.HttpServletRequest
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.slf4j.MDC
 *  org.springframework.dao.DataIntegrityViolationException
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.http.converter.HttpMessageNotReadableException
 *  org.springframework.security.access.AccessDeniedException
 *  org.springframework.web.bind.MethodArgumentNotValidException
 *  org.springframework.web.bind.annotation.ExceptionHandler
 *  org.springframework.web.bind.annotation.RestControllerAdvice
 *  org.springframework.web.servlet.NoHandlerFoundException
 */
package jjcet.attendance.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import jjcet.attendance.dto.response.ErrorResponse;
import jjcet.attendance.exception.CustomException;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String code, String message, HttpServletRequest request, Map<String, String> validationErrors) {
        String path = request != null ? request.getRequestURI() : "unknown";
        String correlationId = MDC.get((String)"correlationId");
        ErrorResponse response = ErrorResponse.builder().status(status.value()).error(status.getReasonPhrase()).code(code).message(message).path(path).validationErrors(validationErrors).correlationId(correlationId).build();
        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(value={CustomException.class})
    public ResponseEntity<ErrorResponse> handleCustom(CustomException ex, HttpServletRequest request) {
        log.warn("Business rule violation: {} (status={}, code={})", new Object[]{ex.getMessage(), ex.getStatus().value(), ex.getErrorCode()});
        return this.buildResponse(ex.getStatus(), ex.getErrorCode(), ex.getMessage(), request, null);
    }

    @ExceptionHandler(value={MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        HashMap<String, String> errors = new HashMap<String, String>();
        ex.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        log.warn("Validation error: {}", errors);
        return this.buildResponse(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed", request, errors);
    }

    @ExceptionHandler(value={HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        String detail = ex.getMessage();
        String userMessage = "Request body is malformed or missing required fields.";
        if (detail != null && detail.contains("StudentType")) {
            userMessage = "Invalid Student Type value. Use DAY_SCHOLAR or HOSTEL.";
        } else if (detail != null && detail.contains("not a valid")) {
            userMessage = "Invalid value provided. Please check dropdown selections.";
        } else if (detail != null && detail.contains("Cannot deserialize")) {
            userMessage = "Invalid field value in request. Check all required fields.";
        }
        log.warn("Unreadable HTTP message: {}", (Object)detail);
        return this.buildResponse(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", userMessage, request, null);
    }

    @ExceptionHandler(value={DataIntegrityViolationException.class})
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        String cause = ex.getRootCause() != null ? ex.getRootCause().getMessage() : ex.getMessage();
        String userMessage = "A record with the same value already exists.";
        if (cause != null) {
            if (cause.contains("email")) {
                userMessage = "Email address is already registered.";
            } else if (cause.contains("register_number") || cause.contains("registerNumber")) {
                userMessage = "Register number is already registered.";
            } else if (cause.contains("employee_id") || cause.contains("employeeId")) {
                userMessage = "Employee ID is already registered.";
            }
        }
        log.warn("Data integrity violation: {}", (Object)cause);
        return this.buildResponse(HttpStatus.CONFLICT, "CONFLICT", userMessage, request, null);
    }

    @ExceptionHandler(value={AccessDeniedException.class})
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        log.warn("Authorization failed for path: {}", (Object)(request != null ? request.getRequestURI() : "unknown"));
        return this.buildResponse(HttpStatus.FORBIDDEN, "FORBIDDEN", "You do not have permission to access this resource", request, null);
    }

    @ExceptionHandler(value={NoHandlerFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(NoHandlerFoundException ex, HttpServletRequest request) {
        log.warn("Resource not found: {}", (Object)ex.getRequestURL());
        return this.buildResponse(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "Requested endpoint not found.", request, null);
    }

    @ExceptionHandler(value={org.springframework.web.servlet.resource.NoResourceFoundException.class})
    public ResponseEntity<ErrorResponse> handleNoResource(org.springframework.web.servlet.resource.NoResourceFoundException ex, HttpServletRequest request) {
        return this.buildResponse(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", ex.getMessage(), request, null);
    }

    @ExceptionHandler(value={Exception.class})
    public ResponseEntity<ErrorResponse> handleException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error occurred: ", (Throwable)ex);
        return this.buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "An unexpected error occurred", request, null);
    }
}
