package com.example.otp.common.util;

import java.security.SecureRandom;

/**
 * Utility class for generating secure random One-Time Passwords (OTP).
 */
public final class OtpGenerator {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int OTP_LENGTH = 6;

    private OtpGenerator() {
        // Private constructor to prevent instantiation
    }

    /**
     * Generates a cryptographically secure 6-digit numeric OTP.
     *
     * @return a 6-digit OTP string (e.g., "054321")
     */
    public static String generateOtp() {
        StringBuilder otp = new StringBuilder(OTP_LENGTH);
        for (int i = 0; i < OTP_LENGTH; i++) {
            otp.append(SECURE_RANDOM.nextInt(10));
        }
        return otp.toString();
    }
}
