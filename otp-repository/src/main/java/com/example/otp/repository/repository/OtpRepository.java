package com.example.otp.repository.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.concurrent.TimeUnit;

/**
 * Repository layer for interacting with Redis to manage OTP data, failed verification attempts,
 * and rate-limiting cooldown flags.
 */
@Repository
public class OtpRepository {

    private static final Logger log = LoggerFactory.getLogger(OtpRepository.class);

    private static final String KEY_PREFIX_OTP = "otp:";
    private static final String KEY_PREFIX_ATTEMPTS = "attempts:";
    private static final String KEY_PREFIX_COOLDOWN = "cooldown:";

    private static final long OTP_TTL_SECONDS = 300; // 5 minutes
    private static final long ATTEMPTS_TTL_SECONDS = 300; // 5 minutes
    private static final long COOLDOWN_TTL_SECONDS = 60; // 60 seconds

    private final StringRedisTemplate redisTemplate;

    /**
     * Constructor-based dependency injection.
     *
     * @param redisTemplate the Spring StringRedisTemplate bean
     */
    public OtpRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Stores an OTP code for a given email address with a 5-minute TTL.
     *
     * @param email the email address
     * @param otp   the generated OTP code
     */
    public void saveOtp(String email, String otp) {
        String key = KEY_PREFIX_OTP + email;
        log.info("Saving OTP for email: {} with TTL of {} seconds", email, OTP_TTL_SECONDS);
        redisTemplate.opsForValue().set(key, otp, OTP_TTL_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * Retrieves the stored OTP for a given email.
     *
     * @param email the email address
     * @return the OTP code, or null if expired or not found
     */
    public String getOtp(String email) {
        String key = KEY_PREFIX_OTP + email;
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * Deletes the stored OTP for a given email.
     *
     * @param email the email address
     */
    public void deleteOtp(String email) {
        String key = KEY_PREFIX_OTP + email;
        log.debug("Deleting OTP key for email: {}", email);
        redisTemplate.delete(key);
    }

    /**
     * Checks if a cooldown flag exists for the given email to prevent spamming.
     *
     * @param email the email address
     * @return true if cooldown exists, false otherwise
     */
    public boolean hasCooldown(String email) {
        String key = KEY_PREFIX_COOLDOWN + email;
        Boolean exists = redisTemplate.hasKey(key);
        return exists != null && exists;
    }

    /**
     * Sets a cooldown flag for the given email with a 60-second TTL.
     *
     * @param email the email address
     */
    public void setCooldown(String email) {
        String key = KEY_PREFIX_COOLDOWN + email;
        log.info("Setting cooldown for email: {} for {} seconds", email, COOLDOWN_TTL_SECONDS);
        redisTemplate.opsForValue().set(key, "active", COOLDOWN_TTL_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * Retrieves the number of failed verification attempts for a given email.
     *
     * @param email the email address
     * @return the number of failed attempts
     */
    public int getFailedAttempts(String email) {
        String key = KEY_PREFIX_ATTEMPTS + email;
        String val = redisTemplate.opsForValue().get(key);
        if (val == null) {
            return 0;
        }
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            log.error("Failed to parse attempts value: {} for email: {}", val, email);
            return 0;
        }
    }

    /**
     * Increments the failed attempts counter for a given email. Sets the TTL of the key to 5 minutes
     * if the key does not already have an expiry set or is newly created.
     *
     * @param email the email address
     * @return the incremented counter value
     */
    public long incrementFailedAttempts(String email) {
        String key = KEY_PREFIX_ATTEMPTS + email;
        Long attempts = redisTemplate.opsForValue().increment(key);
        if (attempts != null && attempts == 1) {
            log.info("First failed attempt for email: {}. Setting attempt TTL of {} seconds", email, ATTEMPTS_TTL_SECONDS);
            redisTemplate.expire(key, ATTEMPTS_TTL_SECONDS, TimeUnit.SECONDS);
        }
        log.info("Failed attempts for email: {} is now: {}", email, attempts);
        return attempts != null ? attempts : 0L;
    }

    /**
     * Clears the failed verification attempts counter for the given email.
     *
     * @param email the email address
     */
    public void deleteFailedAttempts(String email) {
        String key = KEY_PREFIX_ATTEMPTS + email;
        log.debug("Deleting attempts key for email: {}", email);
        redisTemplate.delete(key);
    }
}
