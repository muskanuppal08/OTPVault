package com.example.otp.common.exception;

/**
 * Exception thrown when the provided OTP is incorrect.
 */
public class OtpInvalidException extends OtpException {
    public OtpInvalidException(String message) {
        super(message);
    }
}
