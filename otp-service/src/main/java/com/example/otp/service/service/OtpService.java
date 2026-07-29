package com.example.otp.service.service;

/**
 * Service interface defining operations for OTP management.
 */
public interface OtpService {

    /**
     * Generates and sends a new OTP to the specified email address.
     * Prevents spamming if the cooldown period of 60 seconds is still active.
     *
     * @param email the recipient's email address
     * @return the generated OTP code (in production, this would be sent via email, not returned in response)
     */
    String sendOtp(String email);

    /**
     * Verifies the provided OTP against the stored OTP for the email.
     * Blocks verification if the user exceeds 3 failed attempts.
     * Deletes the OTP and clears attempts on successful verification.
     *
     * @param email the user's email address
     * @param otp   the verification OTP code
     * @return true if verification is successful
     */
    boolean verifyOtp(String email, String otp);

    /**
     * Resends a new OTP to the email address.
     * This replaces the old OTP and resets both the OTP and cooldown TTLs.
     *
     * @param email the recipient's email address
     * @return the newly generated OTP code
     */
    String resendOtp(String email);
}
