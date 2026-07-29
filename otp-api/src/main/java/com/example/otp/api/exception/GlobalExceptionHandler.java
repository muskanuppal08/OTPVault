package com.example.otp.api.exception;

import com.example.otp.api.dto.OtpResponse;
import com.example.otp.common.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller advice to handle exception mappings globally.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(OtpSpamException.class)
    public ResponseEntity<OtpResponse<Void>> handleOtpSpamException(OtpSpamException e) {
        log.warn("OtpSpamException: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(OtpResponse.of(HttpStatus.TOO_MANY_REQUESTS.value(), e.getMessage(), null));
    }

    @ExceptionHandler(OtpBlockedException.class)
    public ResponseEntity<OtpResponse<Void>> handleOtpBlockedException(OtpBlockedException e) {
        log.warn("OtpBlockedException: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(OtpResponse.of(HttpStatus.FORBIDDEN.value(), e.getMessage(), null));
    }

    @ExceptionHandler(OtpExpiredException.class)
    public ResponseEntity<OtpResponse<Void>> handleOtpExpiredException(OtpExpiredException e) {
        log.warn("OtpExpiredException: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(OtpResponse.of(HttpStatus.NOT_FOUND.value(), e.getMessage(), null));
    }

    @ExceptionHandler(OtpInvalidException.class)
    public ResponseEntity<OtpResponse<Void>> handleOtpInvalidException(OtpInvalidException e) {
        log.warn("OtpInvalidException: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(OtpResponse.of(HttpStatus.BAD_REQUEST.value(), e.getMessage(), null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<OtpResponse<Map<String, String>>> handleValidationException(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        log.warn("Validation failure: {}", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(OtpResponse.of(HttpStatus.BAD_REQUEST.value(), "Validation failed", errors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<OtpResponse<Void>> handleGenericException(Exception e) {
        log.error("Unhandled server exception", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(OtpResponse.of(HttpStatus.INTERNAL_SERVER_ERROR.value(), "An unexpected error occurred", null));
    }
}
