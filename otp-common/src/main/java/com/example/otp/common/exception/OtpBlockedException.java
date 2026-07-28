package com.example.otp.common.exception;

/**
 * Exception thrown when verification is blocked due to exceeding max failed attempts.
 */
public class OtpBlockedException extends OtpException {
    public OtpBlockedException(String message) {
        super(message);
    }
}
