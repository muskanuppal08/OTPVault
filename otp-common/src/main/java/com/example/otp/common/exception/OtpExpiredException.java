package com.example.otp.common.exception;

/**
 * Exception thrown when the OTP has expired or does not exist.
 */
public class OtpExpiredException extends OtpException {
    public OtpExpiredException(String message) {
        super(message);
    }
}
