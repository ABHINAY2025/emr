package com.fisec_sse.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.servlet.NoHandlerFoundException;


import java.net.SocketTimeoutException;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NodeAlreadyExistsException.class)
    public ResponseEntity<?> handleNodeExists(NodeAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ParentNodeNotFoundException.class)
    public ResponseEntity<?> handleParentNotFound(ParentNodeNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, Object> details = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                details.put(error.getField(), error.getDefaultMessage())
        );

        return buildResponse("VALIDATION_ERROR", "Invalid request data", HttpStatus.BAD_REQUEST, details);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NoHandlerFoundException ex) {
        Map<String, Object> details = new HashMap<>();
        details.put("exception", ex.getClass().getSimpleName());

        return buildResponse("NOT_FOUND", "Endpoint not found", HttpStatus.NOT_FOUND, details);
    }


    @ExceptionHandler(HttpClientErrorException.Unauthorized.class)
    public ResponseEntity<ErrorResponse> handleUnauthorized(Exception ex) {
        return buildResponse("UNAUTHORIZED", "Authentication required", HttpStatus.UNAUTHORIZED, null);
    }

    @ExceptionHandler(HttpClientErrorException.Forbidden.class)
    public ResponseEntity<ErrorResponse> handleForbidden(Exception ex) {
        return buildResponse("FORBIDDEN", "Insufficient permissions", HttpStatus.FORBIDDEN, null);
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<ErrorResponse> handleNetworkError(ResourceAccessException ex) {
        Map<String, Object> details = Map.of(
                "error", "Connection timeout or DNS error",
                "hint", "Check your endpoint or internet connection"
        );
        return buildResponse("NETWORK_ERROR", "Connection issues", HttpStatus.SERVICE_UNAVAILABLE, details);
    }

    @ExceptionHandler(SocketTimeoutException.class)
    public ResponseEntity<ErrorResponse> handleTimeout(SocketTimeoutException ex) {
        return buildResponse("TIMEOUT_ERROR", "Request timed out", HttpStatus.REQUEST_TIMEOUT, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        Map<String, Object> details = Map.of(
                "exception", ex.getClass().getSimpleName()
        );
        return buildResponse("INTERNAL_ERROR", "Something went wrong", HttpStatus.INTERNAL_SERVER_ERROR, details);
    }

    private ResponseEntity<ErrorResponse> buildResponse(String code, String message, HttpStatus status, Map<String, Object> details) {
        ErrorResponse errorResponse = new ErrorResponse(
                true,
                message,
                code,
                OffsetDateTime.now().toString(),
                details != null ? details : new HashMap<>()
        );

        return new ResponseEntity<>(errorResponse, status);
    }

}
