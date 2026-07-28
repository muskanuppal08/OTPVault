package com.example.otp.common.exception;

/**
 * Exception thrown when an OTP generation request is made within the 60 seconds cooldown limit.
 */
public class OtpSpamException extends OtpException {
    public OtpSpamException(String message) {
        super(message);
    }
}
