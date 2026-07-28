package com.example.otp.common.exception;

/**
 * Base custom exception for OTP Authentication service.
 */
public class OtpException extends RuntimeException {
    public OtpException(String message) {
        super(message);
    }
}
