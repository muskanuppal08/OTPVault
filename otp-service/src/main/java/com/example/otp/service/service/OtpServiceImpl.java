package com.example.otp.service.service;

import com.example.otp.common.exception.*;
import com.example.otp.common.util.OtpGenerator;
import com.example.otp.repository.repository.OtpRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service implementation of OTP management flows.
 * Uses constructor-based dependency injection.
 */
@Service
public class OtpServiceImpl implements OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpServiceImpl.class);
    private static final int MAX_FAILED_ATTEMPTS = 3;

    private final OtpRepository otpRepository;

    /**
     * Constructor injection.
     *
     * @param otpRepository the OtpRepository bean
     */
    public OtpServiceImpl(OtpRepository otpRepository) {
        this.otpRepository = otpRepository;
    }

    @Override
    public String sendOtp(String email) {
        log.info("Request to send OTP received for email: {}", email);

        // 1. Check cooldown to prevent spamming
        if (otpRepository.hasCooldown(email)) {
            log.warn("OTP spam prevention triggered for email: {}", email);
            throw new OtpSpamException("An OTP was recently sent. Please wait 60 seconds before requesting another.");
        }

        // 2. Generate secure 6-digit OTP
        String otp = OtpGenerator.generateOtp();

        // 3. Save OTP in Redis (TTL 5 mins) and set cooldown (TTL 60 secs)
        otpRepository.saveOtp(email, otp);
        otpRepository.setCooldown(email);

        // 4. Clear any previous failed attempts just in case a new OTP is successfully requested
        otpRepository.deleteFailedAttempts(email);

        log.info("OTP generated and stored successfully for email: {}", email);
        return otp;
    }

    @Override
    public boolean verifyOtp(String email, String otp) {
        log.info("Request to verify OTP received for email: {}", email);

        // 1. Check if blocked due to failed attempts
        int failedAttempts = otpRepository.getFailedAttempts(email);
        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            log.warn("Verification blocked for email: {} due to {} failed attempts", email, failedAttempts);
            throw new OtpBlockedException("Too many failed attempts. Verification is blocked until OTP expires.");
        }

        // 2. Retrieve current active OTP
        String storedOtp = otpRepository.getOtp(email);
        if (storedOtp == null) {
            log.warn("OTP expired or not found for email: {}", email);
            throw new OtpExpiredException("OTP has expired or does not exist. Please request a new one.");
        }

        // 3. Compare OTP
        if (storedOtp.equals(otp)) {
            log.info("OTP verification successful for email: {}", email);
            // Delete OTP and attempts counters immediately
            otpRepository.deleteOtp(email);
            otpRepository.deleteFailedAttempts(email);
            return true;
        } else {
            log.warn("Incorrect OTP entered for email: {}", email);
            long incrementedAttempts = otpRepository.incrementFailedAttempts(email);
            if (incrementedAttempts >= MAX_FAILED_ATTEMPTS) {
                throw new OtpBlockedException("Incorrect OTP. Too many failed attempts. Verification is blocked until OTP expires.");
            }
            long remaining = MAX_FAILED_ATTEMPTS - incrementedAttempts;
            throw new OtpInvalidException("Incorrect OTP. You have " + remaining + " attempts remaining.");
        }
    }

    @Override
    public String resendOtp(String email) {
        log.info("Request to resend OTP received for email: {}", email);

        // 1. Check cooldown for resend spam prevention
        if (otpRepository.hasCooldown(email)) {
            log.warn("OTP spam prevention triggered on resend for email: {}", email);
            throw new OtpSpamException("An OTP was recently sent. Please wait 60 seconds before requesting another.");
        }

        // 2. Generate new OTP
        String newOtp = OtpGenerator.generateOtp();

        // 3. Save new OTP (overwriting old OTP and resetting TTL to 5 mins)
        otpRepository.saveOtp(email, newOtp);

        // 4. Reset cooldown flag to 60 seconds
        otpRepository.setCooldown(email);

        // 5. Clear previous failed attempts counter for the new OTP cycle
        otpRepository.deleteFailedAttempts(email);

        log.info("New OTP resent and stored successfully for email: {}", email);
        return newOtp;
    }
}
